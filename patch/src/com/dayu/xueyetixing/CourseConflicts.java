package com.dayu.xueyetixing;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

/** Chooses one meeting per overlapping time range, independently for each teaching week. */
final class CourseConflicts {
    private static final Pattern SUFFIX = Pattern.compile(
            "(?:\\s*\\((?:(?:海甸|儋州|城西|桂林洋)\\s*)?(?:模块\\s*\\d+|(?:第\\s*)?\\d+\\s*(?:班|教学班))\\)|\\s*\\[[男女]\\])+$");

    private CourseConflicts() {}

    static String title(String name) {
        String cleaned = CourseDeduplicator.text(name);
        String base = SUFFIX.matcher(cleaned).replaceFirst("").trim();
        return base.isEmpty() ? cleaned : base;
    }

    static List<Course> resolve(List<Course> courses, Config config) {
        List<Meeting> meetings = new ArrayList<>();
        List<Course> unresolved = new ArrayList<>();
        int lastWeek = 0;
        for (Course course : courses) {
            Hours hours = course.getCustom();
            if (hours == null && course.getSlot() >= 0 && course.getSlot() < config.getPeriods().size()) {
                hours = config.getPeriods().get(course.getSlot());
            }
            if (hours == null || course.getDay() == null || course.getFromWeek() < 1 || course.getToWeek() > 60
                    || course.getFromWeek() > course.getToWeek() || !hours.getStart().isBefore(hours.getEnd())) {
                unresolved.add(course);
                continue;
            }
            meetings.add(new Meeting(course, hours));
            lastWeek = Math.max(lastWeek, course.getToWeek());
        }

        for (int week = 1; week <= lastWeek; week++) {
            for (DayOfWeek day : DayOfWeek.values()) {
                List<Meeting> candidates = new ArrayList<>();
                for (Meeting meeting : meetings) {
                    Course c = meeting.course;
                    if (day == c.getDay() && c.getFromWeek() <= week && week <= c.getToWeek()) candidates.add(meeting);
                }
                select(candidates, week);
            }
        }
        List<Course> result = new ArrayList<>(unresolved);
        for (Meeting meeting : meetings) meeting.emit(result);
        return result;
    }

    private static void select(List<Meeting> candidates, int week) {
        // Settle alternative versions of the same course before comparing different courses.
        List<Meeting> preferred = new ArrayList<>();
        candidates.sort(Comparator.comparing((Meeting m) -> m.start)
                .thenComparing(m -> m.name).thenComparing(m -> m.course.getSample())
                .thenComparing(m -> !m.manual).thenComparing(m -> m.fallback)
                .thenComparing(m -> m.end));
        for (Meeting next : candidates) {
            if (!preferred.isEmpty()) {
                Meeting first = preferred.get(preferred.size() - 1);
                if (first.start.equals(next.start) && first.name.equals(next.name) && first.manual == next.manual
                        && first.course.getSample() == next.course.getSample()) {
                    if (first.end.equals(next.end) && QUALITY.compare(next, first) < 0) {
                        preferred.set(preferred.size() - 1, next);
                    }
                    continue;
                }
            }
            preferred.add(next);
        }
        preferred.sort(QUALITY);
        List<Meeting> selected = new ArrayList<>();
        for (Meeting next : preferred) {
            boolean overlaps = false;
            for (Meeting kept : selected) {
                if (next.start.isBefore(kept.end) && kept.start.isBefore(next.end)) { overlaps = true; break; }
            }
            if (!overlaps) {
                next.weeks.set(week);
                next.fillMetadata(week, candidates);
                selected.add(next);
            }
        }
    }

    private static final Comparator<Meeting> QUALITY = Comparator
            .comparing((Meeting m) -> m.course.getSample()).thenComparing(m -> !m.manual)
            .thenComparing(m -> m.fallback).thenComparingInt(m -> -m.quality)
            .thenComparing(m -> m.start).thenComparing(m -> m.end).thenComparing(m -> m.name);

    private static final class Meeting {
        final Course course;
        final LocalTime start, end;
        final String name, teacher, room;
        final boolean manual, fallback;
        final int quality;
        final BitSet weeks = new BitSet();
        final java.util.Map<Integer, String[]> metadata = new java.util.HashMap<>();

        Meeting(Course course, Hours hours) {
            this.course = course;
            start = hours.getStart(); end = hours.getEnd();
            manual = course.getId().startsWith("manual-");
            fallback = course.getId().contains(":fallback:");
            name = manual ? course.getName() : title(course.getName());
            teacher = course.getTeacher(); room = course.getRoom();
            quality = (teacher.isEmpty() ? 0 : 1) + (room.isEmpty() ? 0 : 1) + (name.endsWith("...") ? 0 : 1);
        }

        void fillMetadata(int week, List<Meeting> candidates) {
            java.util.Set<String> teachers = new java.util.HashSet<>(), rooms = new java.util.HashSet<>();
            if (!manual) for (Meeting other : candidates) {
                if (!other.name.equals(name) || !other.start.equals(start) || other.manual
                        || other.course.getSample() != course.getSample()) continue;
                if (!other.teacher.isEmpty() && (room.isEmpty() || other.room.isEmpty() || room.equals(other.room))) teachers.add(other.teacher);
                if (!other.room.isEmpty() && (teacher.isEmpty() || other.teacher.isEmpty() || teacher.equals(other.teacher))) rooms.add(other.room);
            }
            metadata.put(week, new String[]{teacher.isEmpty() && teachers.size() == 1 ? teachers.iterator().next() : teacher,
                    room.isEmpty() && rooms.size() == 1 ? rooms.iterator().next() : room});
        }

        void emit(List<Course> output) {
            boolean first = true;
            for (int from = weeks.nextSetBit(1); from >= 0;) {
                int to = from;
                String[] fields = metadata.get(from);
                while (weeks.get(to + 1) && java.util.Arrays.equals(fields, metadata.get(to + 1))) to++;
                String id = course.getId();
                if (!first) {
                    String suffix = UUID.nameUUIDFromBytes((id + "/" + from + "/" + to).getBytes(StandardCharsets.UTF_8)).toString();
                    int tail = id.lastIndexOf(':');
                    id = id.startsWith("import-v2:") ? id.substring(0, tail + 1) + suffix : id + "-" + suffix;
                }
                first = false;
                output.add(new Course(id, name, fields[0], fields[1], course.getDay(), course.getSlot(), from, to, course.getCustom(), course.getSample()));
                from = weeks.nextSetBit(to + 1);
            }
        }
    }
}
