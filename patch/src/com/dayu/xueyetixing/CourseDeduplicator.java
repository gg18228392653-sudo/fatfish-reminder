package com.dayu.xueyetixing;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class CourseDeduplicator {
    private CourseDeduplicator() {}

    public static List<Course> normalized(List<Course> courses, Config config) {
        return normalize(courses, config);
    }

    public static List<Course> normalize(List<Course> courses, Config config) {
        return analyze(courses, config).courses;
    }

    public static List<Course> normalizeToday(List<Course> courses, Config config) {
        return normalize(courses, config);
    }

    public static int uniqueCourseCount(List<Course> courses, Config config) {
        return groupedCourses(courses, config).size();
    }

    static List<List<Course>> groupedCourses(List<Course> courses, Config config) {
        Analysis analysis = analyze(courses, config);
        java.util.Map<Group,List<Course>> groups = new java.util.LinkedHashMap<>();
        for(int i=0;i<analysis.courses.size();i++)
            groups.computeIfAbsent(analysis.owners.get(i),unused->new ArrayList<>()).add(analysis.courses.get(i));
        return new ArrayList<>(groups.values());
    }

    public static List<Course> mergeImported(List<Course> existing, List<Course> incoming, Config config, LocalDate semester) {
        List<Course> merged = new ArrayList<Course>();
        for (Course course : existing) if (!course.getSample()) merged.add(course);
        for (Course course : incoming) {
            String id = course.getId();
            if (stamp(id) != null) {
                String[] parts = id.split(":", 6);
                id = "import-v2:" + (semester == null ? "current" : semester.toString()) + ":" + parts[2] + ":" + parts[3] + ":" + parts[4] + ":" + UUID.randomUUID();
            } else id = UUID.randomUUID().toString();
            merged.add(copy(course, id, course.getCustom()));
        }
        return normalize(merged, config);
    }

    static List<Course> replaceImported(List<Course> existing, List<Course> incoming, Config config, LocalDate semester) {
        List<Course> retained = new ArrayList<>();
        for (Course course : existing) {
            String[] source = stamp(course.getId());
            if (source == null || !semester.toString().equals(source[1])) retained.add(course);
        }
        // Keep manual records and other semesters separate from the authoritative import.
        retained.addAll(mergeImported(Collections.emptyList(), incoming, config, semester));
        return retained;
    }

    static List<Course> replaceHainanExport(List<Course> existing, List<Course> incoming, Config config, LocalDate semester) {
        String selected = semester.toString();
        List<Course> retained = new ArrayList<>();
        List<Course> candidates = new ArrayList<>();
        for (Course course : existing) {
            if (course.getSample()) continue;
            String[] source = stamp(course.getId());
            if (source != null && selected.equals(source[1])) continue;
            retained.add(course);
            if (source == null) candidates.add(course);
        }
        for (Course course : incoming) {
            String[] source = stamp(course.getId());
            if (source == null) throw new IllegalArgumentException("Missing workbook course metadata");
            String identity = course.getId() + "/" + course.getDay() + "/" + course.getFromWeek() + "/" + course.getToWeek();
            String id = "import-v2:" + selected + ":" + source[2] + ":" + source[3] + ":" + source[4] + ":"
                    + UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8));
            candidates.add(copy(course, id, course.getCustom()));
        }
        for (Course course : CourseConflicts.resolve(candidates, config)) {
            String[] source = stamp(course.getId());
            if (source != null && selected.equals(source[1])) retained.add(course);
        }
        return retained;
    }

    static String importId(int startNode, int endNode, boolean exact, int index) {
        return "import-v2:pending:" + startNode + ":" + endNode + ":" + (exact ? "exact" : "fallback") + ":" + index;
    }

    private static String[] stamp(String id) {
        if (id == null || !id.startsWith("import-v2:")) return null;
        String[] parts = id.split(":", 6);
        if (parts.length != 6 || !parts[2].matches("\\d{1,3}") || !parts[3].matches("\\d{1,3}")
                || !(parts[4].equals("exact") || parts[4].equals("fallback"))) return null;
        return parts;
    }

    private static Course copy(Course course, String id, Hours hours) {
        return new Course(id, course.getName(), course.getTeacher(), course.getRoom(), course.getDay(), course.getSlot(),
                course.getFromWeek(), course.getToWeek(), hours, course.getSample());
    }

    private static boolean fallbackTime(Course course, String[] source, Config config) {
        if (!source[4].equals("fallback")) return false;
        if (course.getCustom() == null || config == null || config.getPeriods() == null) return true;
        int startNode = Integer.parseInt(source[2]), endNode = Integer.parseInt(source[3]);
        int first = (startNode - 1) / 2, last = (endNode - 1) / 2;
        return first >= 0 && last >= first && last < config.getPeriods().size()
                && course.getCustom().getStart().equals(config.getPeriods().get(first).getStart())
                && course.getCustom().getEnd().equals(config.getPeriods().get(last).getEnd());
    }

    private static List<Course> preferExact(List<Course> courses, Config config) {
        List<Course> result = new ArrayList<Course>(courses);
        for (int i = 0; i < courses.size(); i++) {
            Course fallback = courses.get(i);
            String[] source = stamp(fallback.getId());
            boolean legacy = source == null && fallback.getId().matches("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")
                    && (fallback.getCustom() == null || config != null && fallback.getSlot() >= 0
                    && fallback.getSlot() < config.getPeriods().size()
                    && fallback.getCustom().equals(config.getPeriods().get(fallback.getSlot())));
            if (!legacy && (source == null || !fallbackTime(fallback, source, config) || source[2].equals("0"))) continue;
            Entry from = new Entry(fallback, i, config), target = null;
            BitSet covered = new BitSet(61);
            boolean conflict = false;
            for (int j = 0; j < courses.size(); j++) {
                Course exact = courses.get(j); String[] candidate = stamp(exact.getId());
                if (candidate == null || !candidate[4].equals("exact")) continue;
                if (legacy) {
                    if (config == null || !(candidate[1].equals(config.getSemester().toString()) || candidate[1].equals("pending"))) continue;
                    if (exact.getSlot() != fallback.getSlot() || !candidate[2].equals(String.valueOf(fallback.getSlot() * 2 + 1))
                            || !candidate[3].equals(String.valueOf(fallback.getSlot() * 2 + 2))) continue;
                } else if (!source[1].equals(candidate[1]) || !source[2].equals(candidate[2]) || !source[3].equals(candidate[3])) continue;
                Entry to = new Entry(exact, j, config);
                if (!from.valid || !to.valid || fallback.getDay() != exact.getDay() || fallback.getSample() != exact.getSample()
                        || !from.name.equals(to.name) || !from.teacher.equals(to.teacher) || !from.room.equals(to.room)
                        || fallback.getFromWeek() > exact.getToWeek() || exact.getFromWeek() > fallback.getToWeek()) continue;
                if (target != null && (!target.start.equals(to.start) || !target.end.equals(to.end))) { conflict = true; break; }
                target = to;
                covered.set(exact.getFromWeek(), exact.getToWeek() + 1);
            }
            if (!conflict && target != null && (legacy || covered.nextClearBit(fallback.getFromWeek()) > fallback.getToWeek())) {
                result.set(i, copy(fallback, fallback.getId(), new Hours(target.start, target.end)));
            }
        }
        return result;
    }

    static Analysis analyze(List<Course> courses, Config config) {
        List<Entry> entries = new ArrayList<Entry>();
        if (courses == null) return new Analysis(new ArrayList<Course>(), new ArrayList<Group>(), false);
        courses = preferExact(courses, config);
        for (int i = 0; i < courses.size(); i++) entries.add(new Entry(courses.get(i), i, config));
        for (Entry entry : entries) {
            Set<String> teachers = new HashSet<String>(), rooms = new HashSet<String>();
            for (Entry other : entries) {
                if (!entry.sameSlot(other)) continue;
                boolean importedPair = entry.source != null && other.source != null;
                boolean weeksOverlap = entry.course.getFromWeek() <= other.course.getToWeek()
                        && other.course.getFromWeek() <= entry.course.getToWeek();
                if (importedPair && !weeksOverlap) continue;
                boolean matchAbbreviation = importedPair || entry.name.endsWith("...");
                if (!entry.name.equals(other.name) && !(matchAbbreviation && entry.relatedName(other))) continue;
                if (!other.rawTeacher.isEmpty()) teachers.add(metadata(other.rawTeacher));
                if (!other.rawRoom.isEmpty()) rooms.add(metadata(other.rawRoom));
            }
            if (entry.teacher.isEmpty() && teachers.size() == 1) entry.teacher = teachers.iterator().next();
            if (entry.room.isEmpty() && rooms.size() == 1) entry.room = rooms.iterator().next();
        }
        List<Group> groups = new ArrayList<Group>();
        for (Entry entry : entries) {
            Group exact = null;
            for (Group group : groups) {
                if (group.seed.sameSlot(entry) && group.seed.name.equals(entry.name)
                        && group.seed.teacher.equals(entry.teacher) && group.seed.room.equals(entry.room)) {
                    exact = group;
                    break;
                }
            }
            if (exact == null || !entry.valid) groups.add(new Group(entry));
            else exact.add(new Group(entry));
        }
        boolean merged = false;
        boolean progress;
        do {
            progress = false;
            for (Group source : new ArrayList<Group>(groups)) {
                if (!source.truncated()) continue;
                List<Group> matches = candidates(source, groups);
                if (matches.size() != 1) continue;
                Group target = matches.get(0);
                boolean conflict = false;
                for (Group other : groups) {
                    if (other == source || !other.truncated() || source.compatible(other)) continue;
                    if (candidates(other, groups).contains(target)) { conflict = true; break; }
                }
                if (conflict) continue;
                target.add(source);
                groups.remove(source);
                merged = true;
                progress = true;
                break;
            }
        } while (progress);
        Collections.sort(groups, new Comparator<Group>() {
            public int compare(Group a, Group b) { return Integer.compare(a.firstIndex(), b.firstIndex()); }
        });
        List<Course> output = new ArrayList<Course>();
        List<Group> owners = new ArrayList<Group>();
        Set<String> used = new HashSet<String>();
        for (Course course : courses) used.add(course.getId());
        for (Group group : groups) {
            if (group.overlap) merged = true;
            group.emit(output, owners, used);
        }
        return new Analysis(output, owners, merged);
    }

    private static List<Group> candidates(Group source, List<Group> groups) {
        List<Group> result = new ArrayList<Group>();
        for (Group target : groups) {
            if (target == source || !source.seed.sameSlot(target.seed) || !source.weeks.intersects(target.weeks)
                    || !source.compatible(target)) continue;
            if (!target.truncated() && !source.prefix().isEmpty() && target.name.startsWith(source.prefix())) {
                result.add(target);
            }
        }
        return result;
    }

    static final class Analysis {
        final List<Course> courses;
        final List<Group> owners;
        final boolean merged;
        Analysis(List<Course> courses, List<Group> owners, boolean merged) {
            this.courses = courses; this.owners = owners; this.merged = merged;
        }
    }

    static String text(String value) {
        if (value == null) return "";
        String plain = value.replaceAll("(?is)<(?:script|style)\\b[^>]*>.*?</(?:script|style)\\s*>", "")
                .replaceAll("(?i)<(?:br|/p|/div)\\s*/?>", " ").replaceAll("<[^>]+>", "");
        java.util.regex.Matcher entities = java.util.regex.Pattern.compile("&#(x[0-9a-fA-F]+|[0-9]+);").matcher(plain);
        StringBuffer decoded = new StringBuffer();
        while (entities.find()) {
            try {
                String token = entities.group(1);
                int cp = Integer.parseInt(token.startsWith("x") ? token.substring(1) : token, token.startsWith("x") ? 16 : 10);
                entities.appendReplacement(decoded, java.util.regex.Matcher.quoteReplacement(new String(Character.toChars(cp))));
            } catch (RuntimeException invalid) { entities.appendReplacement(decoded, java.util.regex.Matcher.quoteReplacement(entities.group())); }
        }
        entities.appendTail(decoded);
        String normalized = Normalizer.normalize(decoded.toString().replace("&nbsp;", " ").replace("&lt;", "<")
                .replace("&gt;", ">").replace("&quot;", "\"").replace("&apos;", "'").replace("&amp;", "&"), Normalizer.Form.NFKC);
        StringBuilder out = new StringBuilder();
        boolean space = false;
        for (int i = 0; i < normalized.length();) {
            int cp = normalized.codePointAt(i);
            i += Character.charCount(cp);
            if (Character.getType(cp) == Character.FORMAT) continue;
            if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)) space = out.length() > 0;
            else {
                if (space) out.append(' ');
                out.appendCodePoint(cp); space = false;
            }
        }
        return out.toString();
    }

    public static String cleanTeacher(String value) {
        String text = text(value).replaceFirst("^(?:教师|老师|任课教师|授课教师)\\s*[:：]\\s*", "");
        text = text.replaceFirst("\\s*(?:学分|学时|总学时|课程学分|节次|上课节次)\\s*[:：].*$", "").trim();
        String className="(?:(?:\\(?(?:海甸|儋州|城西|桂林洋)\\)?\\s*)?)(?:[男女]\\s*)?(?:\\d{1,3}\\s*(?:班|班级|教学班)|[男女]班|模块\\s*\\d{1,3})";
        List<String> unique = new ArrayList<String>();
        for (String part : text.split("[、,，;；]+")) {
            String name=part.trim();
            if(name.matches("\\(?"+className+"\\)?")||name.matches("(?:班级|分组|教学班|班号)\\s*:.*")||name.matches("[-—]+|无|暂无|未安排|待定|未填写"))continue;
            name=name.replaceFirst("(?:\\s+|\\()"+className+"\\)?$", "").trim();
            if (!name.isEmpty() && !unique.contains(name)) unique.add(name);
        }
        return String.join("、", unique);
    }

    private static final java.util.regex.Pattern SPORT_NAME = java.util.regex.Pattern.compile(
            "^(体育[0-9]+)(?:\\s*\\[(?:男|女)(?:\\]|\\.\\.\\.))?"
            + "(?:\\s*\\((?:海甸|儋州|城西|桂林洋)?\\s*\\d{1,3}班\\))?$");

    private static String sportName(String value) {
        java.util.regex.Matcher match = SPORT_NAME.matcher(text(value));
        return match.matches() ? match.group(1) : "";
    }

    private static String metadata(String value) {
        return text(value).replaceAll("\\s+", "");
    }

    private static String key(String... values) {
        StringBuilder out = new StringBuilder();
        for (String value : values) out.append(value.length()).append(':').append(value);
        return out.toString();
    }

    private static final class Entry {
        final Course course;
        final String[] source;
        final int index;
        final String name, rawTeacher, rawRoom;
        String teacher, room;
        final LocalTime start, end;
        final boolean valid;
        Entry(Course course, int index, Config config) {
            if (course == null) throw new IllegalArgumentException("null course");
            this.course = course; this.index = index; source = stamp(course.getId());
            String originalName = text(course.getName()), sport = source == null ? "" : sportName(originalName);
            name = sport.isEmpty() ? originalName : sport;
            String teacherValue = cleanTeacher(course.getTeacher()), roomValue = text(course.getRoom());
            rawTeacher = metadata(name).equals(metadata(teacherValue)) ? "" : teacherValue;
            String roomKey = metadata(roomValue), nameKey = metadata(name);
            boolean repeatedName = roomKey.equals(nameKey)
                    || !sport.isEmpty() && sport.equals(sportName(roomValue))
                    || roomKey.endsWith("...") && roomKey.length() > 3 && nameKey.startsWith(roomKey.substring(0, roomKey.length() - 3))
                    || source != null && nameKey.endsWith("...") && nameKey.length() > 3
                    && roomKey.startsWith(nameKey.substring(0, nameKey.length() - 3));
            rawRoom = repeatedName ? "" : source == null ? roomValue : roomValue
                    .replaceFirst("(?i)\\s+(?:(?:QQ(?:群号)?|群号)\\s*[:：]?\\s*)?\\d{8,12}$", "");
            teacher = metadata(rawTeacher); room = metadata(rawRoom);
            Hours hours = course.getCustom();
            if (hours == null && config != null && config.getPeriods() != null
                    && course.getSlot() >= 0 && course.getSlot() < config.getPeriods().size())
                hours = config.getPeriods().get(course.getSlot());
            start = hours == null ? null : hours.getStart(); end = hours == null ? null : hours.getEnd();
            valid = !name.isEmpty() && course.getDay() != null && course.getFromWeek() >= 1
                    && course.getToWeek() >= course.getFromWeek() && course.getToWeek() <= 60
                    && start != null && end != null && start.isBefore(end);
        }
        boolean relatedName(Entry other) {
            if (name.equals(other.name)) return true;
            if (name.endsWith("...") && name.length() > 3 && !other.name.endsWith("..."))
                return other.name.startsWith(text(name.substring(0, name.length() - 3)));
            if (other.name.endsWith("...") && other.name.length() > 3 && !name.endsWith("..."))
                return name.startsWith(text(other.name.substring(0, other.name.length() - 3)));
            return false;
        }
        boolean sameSlot(Entry other) {
            return valid && other.valid && course.getSample() == other.course.getSample()
                    && (source == null || other.source == null || source[1].equals(other.source[1]))
                    && course.getDay() == other.course.getDay() && start.equals(other.start) && end.equals(other.end);
        }
    }

    private static final class Group {
        final Entry seed;
        final List<Entry> entries = new ArrayList<Entry>();
        final BitSet weeks = new BitSet(61);
        String name, teacher, room;
        boolean overlap;
        Group(Entry entry) {
            seed = entry; entries.add(entry); name = entry.name; teacher = entry.rawTeacher; room = entry.rawRoom;
            if (entry.valid) weeks.set(entry.course.getFromWeek(), entry.course.getToWeek() + 1);
        }
        int firstIndex() {
            int first = Integer.MAX_VALUE;
            for (Entry entry : entries) first = Math.min(first, entry.index);
            return first;
        }
        boolean truncated() { return name.endsWith("..."); }
        String prefix() { return truncated() ? text(name.substring(0, name.length() - 3)) : ""; }
        boolean compatible(Group other) {
            return seed.teacher.equals(other.seed.teacher) && seed.room.equals(other.seed.room);
        }
        void add(Group other) {
            overlap |= other.overlap || weeks.intersects(other.weeks);
            weeks.or(other.weeks); entries.addAll(other.entries);
            if (truncated() && !other.truncated()) name = other.name;
            if (teacher.isEmpty()) teacher = other.teacher;
            if (room.isEmpty()) room = other.room;
        }
        void emit(List<Course> output, List<Group> owners, Set<String> used) {
            if (!seed.valid) { output.add(seed.course); owners.add(this); return; }
            Collections.sort(entries, new Comparator<Entry>() {
                public int compare(Entry a, Entry b) { return Integer.compare(a.index, b.index); }
            });
            Set<String> assigned = new HashSet<String>();
            int from = weeks.nextSetBit(1);
            while (from >= 0) {
                int to = weeks.nextClearBit(from) - 1;
                Entry representative = entries.get(0), anchor = null;
                for (Entry entry : entries) {
                    if (entry.course.getFromWeek() <= to && entry.course.getToWeek() >= from
                            && !assigned.contains(entry.course.getId())) { anchor = entry; break; }
                }
                String id;
                if (anchor != null) id = anchor.course.getId();
                else {
                    String base = key(representative.course.getId(), name, teacher, room, String.valueOf(from), String.valueOf(to));
                    int suffix = 0;
                    do { id = "dedup-" + UUID.nameUUIDFromBytes((base + ":" + suffix++).getBytes(StandardCharsets.UTF_8)); }
                    while (used.contains(id));
                }
                assigned.add(id); used.add(id);
                Course old = representative.course;
                Course result = new Course(id, name, teacher, room, old.getDay(), old.getSlot(), from, to, old.getCustom(), old.getSample());
                for (Entry entry : entries) if (entry.course.equals(result)) { result = entry.course; break; }
                output.add(result); owners.add(this);
                from = weeks.nextSetBit(to + 1);
            }
        }
    }
}
