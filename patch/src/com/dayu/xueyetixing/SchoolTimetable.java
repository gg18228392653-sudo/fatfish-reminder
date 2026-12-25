package com.dayu.xueyetixing;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

public final class SchoolTimetable {
    private static final String PREFS = "school-section-times";
    private static final String MIGRATION = "ref_wakeup_20261203_v1";
    private static final String SOURCE = "2026-11-30";
    private static final AtomicBoolean RUNNING = new AtomicBoolean();
    private static final String[] REFERENCE = {
        "07:40", "08:25", "08:35", "09:20", "09:45", "10:30", "10:40", "11:25",
        "14:30", "15:15", "15:25", "16:10", "16:35", "17:20", "17:30", "18:15",
        "19:20", "20:05", "20:15", "21:00"
    };
    private static final Reference[] ROOMS = {
        new Reference("线性代数A1", DayOfWeek.TUESDAY, 0, "(海甸)5-314"),
        new Reference("高等数学A1上", DayOfWeek.WEDNESDAY, 0, "(海甸)5-114"),
        new Reference("高等数学A1上", DayOfWeek.FRIDAY, 0, "(海甸)4-201"),
        new Reference("高等数学A1上", DayOfWeek.TUESDAY, 1, "(海甸)4-208"),
        new Reference("大学英语1(海甸模块6)", DayOfWeek.WEDNESDAY, 1, "(海甸)4-301"),
        new Reference("高级语言程序设计B", DayOfWeek.WEDNESDAY, 2, "(海甸)4-307"),
        new Reference("大学英语1(海甸模块6)", DayOfWeek.THURSDAY, 2, "海甸网络教学01"),
        new Reference("工程制图与CAD", DayOfWeek.TUESDAY, 3, "(海甸)9-301计算机基础实验室"),
        new Reference("体育1[男](海甸7班)", DayOfWeek.THURSDAY, 3, "(海甸)第一运动场A"),
        new Reference("线性代数A1", DayOfWeek.FRIDAY, 3, "(海甸)5-314"),
        new Reference("军事理论", DayOfWeek.WEDNESDAY, 4, "(海甸)4-415"),
        new Reference("高级语言程序设计实验B", DayOfWeek.THURSDAY, 4, "(海甸)9-403计算机基础")
    };
    private SchoolTimetable() {}

    static final int SECTION_MINUTES = 45;
    static final int BREAK_MINUTES = 10;
    static final int PERIOD_MINUTES = SECTION_MINUTES * 2 + BREAK_MINUTES;

    static List<Hours> splitPeriod(Hours period) {
        if (!period.getStart().isBefore(period.getEnd()) || !period.getStart().plusMinutes(PERIOD_MINUTES).equals(period.getEnd()))
            return Collections.singletonList(period);
        LocalTime start = period.getStart();
        return java.util.Arrays.asList(new Hours(start, start.plusMinutes(SECTION_MINUTES)),
                new Hours(start.plusMinutes(SECTION_MINUTES + BREAK_MINUTES), period.getEnd()));
    }

    static List<Hours> sectionNodes(Context context, StudyState state) {
        List<Hours> saved = savedNodes(context);
        if (saved != null) {
            if (!hasLegacyMorningTimes(saved)) return saved;
            List<Hours> reference = referenceNodes();
            // The exact old generated profile is recognizable even without imported course IDs.
            if (!isLegacyProfile(saved, reference) && !matchesHainanTimes(state)) return saved;
            List<Hours> corrected = new ArrayList<>(saved);
            corrected.set(0, reference.get(0));
            corrected.set(1, reference.get(1));
            return valid(corrected) ? Collections.unmodifiableList(corrected) : saved;
        }
        if (matchesHainanTimes(state)) return referenceNodes();
        List<Hours> pairs = state.getConfig().getPeriods();
        if (pairs.size() != 5) return null;
        List<Hours> sections = new ArrayList<>();
        for (Hours pair : pairs) {
            List<Hours> split = splitPeriod(pair);
            if (split.size() != 2) return null;
            sections.addAll(split);
        }
        return valid(sections) ? sections : null;
    }

    private static boolean hasLegacyMorningTimes(List<Hours> sections) {
        Hours first = sections.get(0);
        Hours second = sections.get(1);
        if (!second.getStart().equals(LocalTime.of(8, 52)) || !second.getEnd().equals(LocalTime.of(9, 35))) return false;
        // Include partially corrected copies of the old pair, without treating other edits as defaults.
        return (first.getStart().equals(LocalTime.of(8, 0)) || first.getStart().equals(LocalTime.of(7, 40)))
                && !first.getEnd().isBefore(LocalTime.of(8, 25)) && !first.getEnd().isAfter(LocalTime.of(8, 45));
    }

    private static boolean isLegacyProfile(List<Hours> saved, List<Hours> reference) {
        LocalTime firstEnd = saved.get(0).getEnd();
        return (firstEnd.equals(LocalTime.of(8, 42)) || firstEnd.equals(LocalTime.of(8, 45)))
                && saved.subList(2, saved.size()).equals(reference.subList(2, reference.size()));
    }

    static List<Hours> referenceNodes() {
        List<Hours> reference = new ArrayList<>();
        for (int i = 0; i < REFERENCE.length; i += 2) {
            reference.add(new Hours(LocalTime.parse(REFERENCE[i]), LocalTime.parse(REFERENCE[i + 1])));
        }
        return Collections.unmodifiableList(reference);
    }

    static boolean matchesHainanTimes(StudyState state) {
        List<Hours> reference = referenceNodes();
        Set<Integer> matchingPairs = new HashSet<>();
        for (Course course : state.getCourses()) {
            if (course.getSample() || course.getCustom() == null || course.getId() == null) continue;
            String[] source = course.getId().split(":", 6);
            if (source.length != 6 || !"import-v2".equals(source[0]) || !"exact".equals(source[4])) continue;
            int first = course.getSlot() * 2;
            if (first < 0 || first + 1 >= reference.size() || !String.valueOf(first + 1).equals(source[2])
                    || !String.valueOf(first + 2).equals(source[3])) continue;
            Hours hours = course.getCustom();
            if (reference.get(first).getStart().equals(hours.getStart())
                    && reference.get(first + 1).getEnd().equals(hours.getEnd())) matchingPairs.add(first);
        }
        // Require matching anchors across the schedule, so the scale stays consistent when paging weeks.
        return matchingPairs.contains(0) && matchingPairs.size() >= 3;
    }

    public static boolean isCalibrated(Context context) {
        return readNodes(context.getSharedPreferences(PREFS, 0)) != null;
    }

    static List<Hours> savedNodes(Context context) {
        return readNodes(context.getSharedPreferences(PREFS, 0));
    }

    static boolean restoreNodes(Context context, List<Hours> previous) {
        if (previous != null) return saveNodes(context, previous);
        return context.getSharedPreferences(PREFS, 0).edit().remove("calibrated").commit();
    }

    public static boolean saveNodes(Context context, List<Hours> nodes) {
        if (!valid(nodes)) throw new IllegalArgumentException("逐节时间须包含10节且顺序无交叠");
        return putNodes(context.getSharedPreferences(PREFS, 0).edit(), nodes).putBoolean("calibrated", true).commit();
    }

    private static SharedPreferences.Editor putNodes(SharedPreferences.Editor editor, List<Hours> nodes) {
        for (int i = 0; i < 10; i++) {
            editor.putString("node_" + (i + 1) + "_start", nodes.get(i).getStart().toString());
            editor.putString("node_" + (i + 1) + "_end", nodes.get(i).getEnd().toString());
        }
        return editor;
    }

    private static List<Hours> readNodes(SharedPreferences prefs) {
        if (!prefs.getBoolean("calibrated", false)) return null;
        try {
            List<Hours> result = new ArrayList<Hours>();
            for (int i = 1; i <= 10; i++) result.add(new Hours(LocalTime.parse(prefs.getString("node_" + i + "_start", "")),
                    LocalTime.parse(prefs.getString("node_" + i + "_end", ""))));
            return valid(result) ? Collections.unmodifiableList(result) : null;
        } catch (RuntimeException invalid) { return null; }
    }

    private static boolean valid(List<Hours> nodes) {
        if (nodes == null || nodes.size() != 10) return false;
        LocalTime previous = null;
        for (Hours hours : nodes) {
            if (hours == null || hours.getStart() == null || hours.getEnd() == null || !hours.getStart().isBefore(hours.getEnd())
                    || previous != null && hours.getStart().isBefore(previous)) return false;
            previous = hours.getEnd();
        }
        return true;
    }

    public static void install(Context context) {
        Context app = context.getApplicationContext();
        SharedPreferences prefs = app.getSharedPreferences(PREFS, 0);
        if (prefs.getBoolean(MIGRATION, false) || !RUNNING.compareAndSet(false, true)) return;
        StoreBridge.load(app, (loaded, error) -> {
            if (error != null || loaded == null || !matches(loaded.getCourses())) { RUNNING.set(false); return; }
            AtomicBoolean matched = new AtomicBoolean();
            StoreBridge.save(app, state -> {
                if (!matches(state.getCourses())) return state;
                matched.set(true);
                List<Course> changed = corrected(state.getCourses());
                if (changed == null) return state;
                try { snapshot(app.getFilesDir(), state.getCourses()); }
                catch (IOException failure) { throw new IllegalStateException("Course backup failed", failure); }
                return new StudyState(state.getTodos(), changed, state.getExams(), state.getConfig(), state.getReady(),
                        state.getSent(), state.getArmedKeys(), state.getAlarmTimes());
            }, failure -> {
                try {
                    if (failure == null && matched.get()) {
                        SharedPreferences.Editor editor = prefs.edit();
                        if (readNodes(prefs) == null) {
                            putNodes(editor, referenceNodes()).putBoolean("calibrated", true);
                        }
                        editor.putBoolean(MIGRATION, true).commit();
                    }
                } finally { RUNNING.set(false); }
            });
        });
    }

    private static String[] source(Course course) {
        if (course == null || course.getSample() || course.getId() == null || course.getFromWeek() != 14 || course.getToWeek() != 14) return null;
        String[] parts = course.getId().split(":", 6);
        if (parts.length != 6 || !"import-v2".equals(parts[0]) || !SOURCE.equals(parts[1]) || !"exact".equals(parts[4])) return null;
        int expected = course.getSlot() * 2 + 1;
        if (!String.valueOf(expected).equals(parts[2]) || !(String.valueOf(expected + 1).equals(parts[3])
                || expected == 9 && "11".equals(parts[3]))) return null;
        return parts;
    }

    private static Reference reference(Course course) {
        for (Reference reference : ROOMS) if (reference.name.equals(course.getName()) && reference.day == course.getDay()
                && reference.slot == course.getSlot()) return reference;
        return null;
    }

    static boolean matches(List<Course> courses) {
        if (courses == null) return false;
        Set<Reference> matched = new HashSet<Reference>();
        for (Course course : courses) if (source(course) != null) {
            Reference reference = reference(course);
            if (reference != null) matched.add(reference);
        }
        return matched.size() >= 8;
    }

    static List<Course> corrected(List<Course> courses) {
        List<Course> result = new ArrayList<Course>(courses);
        boolean changed = false;
        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            String[] parts = source(course);
            if (parts == null) continue;
            Reference reference = reference(course);
            if (reference == null) continue;
            String room = course.getRoom();
            if (room == null || room.trim().isEmpty()) room = reference.room;
            String id = course.getId();
            Hours custom = course.getCustom();
            if (course.getSlot() == 4 && "9".equals(parts[2]) && "11".equals(parts[3]) && custom != null
                    && custom.getStart().equals(LocalTime.of(19, 20)) && custom.getEnd().equals(LocalTime.of(21, 55))
                    && ((course.getDay() == DayOfWeek.WEDNESDAY && "军事理论".equals(course.getName()))
                    || (course.getDay() == DayOfWeek.THURSDAY && "高级语言程序设计实验B".equals(course.getName())))) {
                id = parts[0] + ":" + parts[1] + ":9:10:" + parts[4] + ":" + parts[5];
                custom = new Hours(custom.getStart(), LocalTime.of(21, 0));
            }
            if (!id.equals(course.getId()) || !room.equals(course.getRoom())) {
                result.set(i, new Course(id, course.getName(), course.getTeacher(), room, course.getDay(), course.getSlot(),
                        course.getFromWeek(), course.getToWeek(), custom, course.getSample()));
                changed = true;
            }
        }
        return changed ? result : null;
    }

    private static void snapshot(File files, List<Course> courses) throws IOException {
        File directory = new File(files, "school-reference-backups");
        if (!directory.isDirectory() && !directory.mkdirs()) throw new IOException("Course backup directory unavailable");
        File backup = File.createTempFile("courses-before-" + MIGRATION + "-", ".bin", directory);
        try (FileOutputStream stream = new FileOutputStream(backup); DataOutputStream out = new DataOutputStream(stream)) {
            out.writeInt(0x53524631); out.writeInt(courses.size());
            for (Course course : courses) {
                out.writeUTF(course.getId()); out.writeUTF(course.getName()); out.writeUTF(course.getTeacher()); out.writeUTF(course.getRoom());
                out.writeUTF(course.getDay().name()); out.writeInt(course.getSlot()); out.writeInt(course.getFromWeek()); out.writeInt(course.getToWeek());
                out.writeBoolean(course.getCustom() != null);
                if (course.getCustom() != null) { out.writeUTF(course.getCustom().getStart().toString()); out.writeUTF(course.getCustom().getEnd().toString()); }
                out.writeBoolean(course.getSample());
            }
            out.flush(); stream.getFD().sync();
        }
        try (DataInputStream in = new DataInputStream(new FileInputStream(backup))) {
            if (in.readInt() != 0x53524631 || in.readInt() != courses.size()) throw new IOException("Course backup verification failed");
            for (Course course : courses) {
                if (!in.readUTF().equals(course.getId()) || !in.readUTF().equals(course.getName()) || !in.readUTF().equals(course.getTeacher())
                        || !in.readUTF().equals(course.getRoom()) || !in.readUTF().equals(course.getDay().name()) || in.readInt() != course.getSlot()
                        || in.readInt() != course.getFromWeek() || in.readInt() != course.getToWeek()) throw new IOException("Course backup verification failed");
                boolean custom = in.readBoolean();
                if (custom != (course.getCustom() != null)) throw new IOException("Course backup verification failed");
                if (custom && (!in.readUTF().equals(course.getCustom().getStart().toString()) || !in.readUTF().equals(course.getCustom().getEnd().toString())))
                    throw new IOException("Course backup verification failed");
                if (in.readBoolean() != course.getSample()) throw new IOException("Course backup verification failed");
            }
            if (in.read() != -1) throw new IOException("Course backup verification failed");
        }
    }

    private static final class Reference {
        final String name, room;
        final DayOfWeek day;
        final int slot;
        Reference(String name, DayOfWeek day, int slot, String room) { this.name = name; this.day = day; this.slot = slot; this.room = room; }
    }
}
