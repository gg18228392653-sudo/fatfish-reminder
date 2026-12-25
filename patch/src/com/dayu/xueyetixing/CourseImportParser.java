package com.dayu.xueyetixing;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CourseImportParser {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int MAX_COURSES = 500;
    private static final int MAX_WEEK = 60;
    private static final int MAX_NODE = 100;
    private static final Pattern CLOCK = Pattern.compile("^(\\d{1,2}):(\\d{2})(?::(\\d{2}))?$");
    private static final Pattern WEEK_RANGE = Pattern.compile("(\\d{1,2})(?:\\s*[-~至到]\\s*(\\d{1,2}))?");
    private static final Pattern NODE_RANGE = Pattern.compile("^第?\\s*(\\d{1,3})(?:\\s*[-~至到]\\s*(\\d{1,3}))?\\s*节?$");

    public static final class Result {
        public final List<Course> courses;
        public final List<String> warnings;
        public final LocalDate semester;

        Result(List<Course> courses, List<String> warnings, LocalDate semester) {
            this.courses = Collections.unmodifiableList(new ArrayList<Course>(courses));
            this.warnings = Collections.unmodifiableList(new ArrayList<String>(warnings));
            this.semester = semester;
        }
    }

    public static final class MissingTime {
        public final String name;
        public final String courseName;
        public final int rowIndex;
        public final int startNode;
        public final int endNode;
        public final String key;
        private MissingTime(String name, int rowIndex, int startNode, int endNode) {
            this.name = name; this.courseName = name; this.rowIndex = rowIndex;
            this.startNode = startNode; this.endNode = endNode; this.key = startNode + "-" + endNode;
        }
    }

    public static final class MissingTimesException extends Exception {
        public final String source;
        public final List<MissingTime> missing;
        private MissingTimesException(String source, List<MissingTime> missing) {
            super(missingMessage(missing)); this.source = source;
            this.missing = Collections.unmodifiableList(new ArrayList<MissingTime>(missing));
        }
    }

    private static String missingMessage(List<MissingTime> missing) {
        StringBuilder message = new StringBuilder("请补充学校准确上课时间：");
        for (int i = 0; i < missing.size(); i++) {
            MissingTime item = missing.get(i);
            if (i > 0) message.append('；');
            message.append('“').append(item.name).append("”第").append(item.startNode);
            if (item.endNode != item.startNode) message.append('-').append(item.endNode);
            message.append('节');
        }
        return message.toString();
    }

    public static String applyCourseTime(String input, int rowIndex, Hours supplied) throws Exception {
        Object root = editableJson(input);
        List<Object> rows = editableRows(root);
        if (rowIndex < 0 || rowIndex >= rows.size()) throw invalid("课程序号超出范围");
        putCourseTime(map(rows.get(rowIndex)), supplied);
        return jsonText(root);
    }

    public static String supplyTimes(String input, Map<String, Hours> supplied) throws Exception {
        if (supplied == null) throw invalid("缺少补充时间");
        Object root = editableJson(input);
        for (Object value : editableRows(root)) {
            Map<String, Object> row = map(value);
            Object nodeValue = first(row, "startNode", "node");
            if (nodeValue == null) continue;
            int start = integer(nodeValue, "开始节次", 1, MAX_NODE);
            Object endValue = row.get("endNode"), stepValue = row.get("step");
            int end = endValue != null ? integer(endValue, "结束节次", start, MAX_NODE)
                    : stepValue != null ? start + integer(stepValue, "节数", 1, MAX_NODE) - 1 : start;
            Hours time = supplied.get(start + "-" + end);
            if (time != null && first(row, "start", "startTime", "custom") == null) putCourseTime(row, time);
        }
        return jsonText(root);
    }

    private static void putCourseTime(Map<String, Object> row, Hours supplied) throws Exception {
        if (supplied == null || supplied.getStart() == null || supplied.getEnd() == null
                || !supplied.getStart().isBefore(supplied.getEnd())) throw invalid("补充的结束时间必须晚于开始时间");
        row.put("start", supplied.getStart().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        row.put("end", supplied.getEnd().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private static Object editableJson(String input) throws Exception {
        if (input == null || input.length() > MAX_BYTES || input.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES)
            throw invalid("补充时间的课程数据为空或超过2MB");
        String text = input.trim();
        if (text.startsWith("\ufeff")) text = text.substring(1).trim();
        if (!text.startsWith("{") && !text.startsWith("[")) throw invalid("补充时间仅支持JSON课程数据");
        return new Json(text).read();
    }

    private static List<Object> editableRows(Object root) throws Exception {
        if (root instanceof List) return list(root);
        Map<String, Object> object = map(root);
        Object rows = first(object, "courses", "courseList", "data");
        if (rows instanceof Map) return editableRows(rows);
        if (rows instanceof List) return list(rows);
        if (rows == null && has(object, "courseName", "name")) {
            List<Object> one = new ArrayList<Object>(); one.add(object); return one;
        }
        throw invalid("JSON未包含课程数组");
    }

    private static String jsonText(Object value) throws Exception {
        StringBuilder result = new StringBuilder(); appendJson(value, result);
        String output = result.toString();
        if (output.length() > MAX_BYTES || output.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) throw invalid("补充后的课程数据超过2MB");
        return output;
    }

    private static void appendJson(Object value, StringBuilder result) throws Exception {
        if (value == null) { result.append("null"); return; }
        if (value instanceof Number || value instanceof Boolean) { result.append(value); return; }
        if (value instanceof String) {
            result.append('"'); String text = (String) value;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '"' || c == '\\') result.append('\\').append(c);
                else if (c < 32) result.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                else result.append(c);
            }
            result.append('"'); return;
        }
        boolean first = true;
        if (value instanceof List) {
            result.append('[');
            for (Object item : list(value)) { if (!first) result.append(','); first = false; appendJson(item, result); }
            result.append(']'); return;
        }
        result.append('{');
        for (Map.Entry<String, Object> entry : map(value).entrySet()) {
            if (!first) result.append(','); first = false;
            appendJson(entry.getKey(), result); result.append(':'); appendJson(entry.getValue(), result);
        }
        result.append('}');
    }

    public static Result parse(String input, Config config) throws Exception {
        if (input == null || input.trim().isEmpty()) throw invalid("输入为空");
        if (input.length() > MAX_BYTES || input.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES)
            throw invalid("输入超过2MB");
        if (config == null || config.getPeriods() == null || config.getPeriods().isEmpty())
            throw invalid("缺少作息配置");
        String text = input.trim();
        if (text.charAt(0) == '\ufeff') text = text.substring(1).trim();
        State state = new State(config);
        List<Object> lines = wakeupLines(text);
        if (lines != null) {
            readWakeup(lines, state);
        } else if (text.startsWith("{") || text.startsWith("[")) {
            readJson(new Json(text).read(), state);
        } else {
            readCsv(text, state);
        }
        if (!state.missing.isEmpty()) throw new MissingTimesException(input, state.missing);
        if (state.courses.isEmpty()) throw invalid("未识别到有效课程");
        return new Result(CourseDeduplicator.normalize(state.courses, config), new ArrayList<String>(state.warnings), state.semester);
    }

    public static LocalDate suggestSemester(Result result, Config config, boolean hasCourses, LocalDate today) {
        if (result.semester != null) return result.semester;
        return config.getSemester();
    }

    public static int visibleWeek(List<Course> courses, Config config, LocalDate today) {
        long current = Math.floorDiv(java.time.temporal.ChronoUnit.DAYS.between(config.getSemester(), today), 7) + 1;
        int best = 1;
        long distance = Long.MAX_VALUE;
        for (Course course : courses) {
            if (course.getSample()) continue;
            int candidate = (int)Math.max(course.getFromWeek(), Math.min(current, course.getToWeek()));
            long delta = Math.abs(candidate - current);
            if (delta < distance || delta == distance && candidate < best) { best = candidate; distance = delta; }
        }
        return best;
    }

    private static final class State {
        final List<Course> courses = new ArrayList<Course>();
        final Set<String> warnings = new LinkedHashSet<String>();
        final Map<Integer, Hours> times = new LinkedHashMap<Integer, Hours>();
        final List<Hours> periods;
        final List<MissingTime> missing = new ArrayList<MissingTime>();
        boolean requireExactTimes;
        LocalDate semester;
        int sourceCount;
        State(Config config) throws Exception {
            periods = new ArrayList<Hours>(config.getPeriods());
            for (Hours h : periods) {
                if (h == null || h.getStart() == null || h.getEnd() == null || !h.getStart().isBefore(h.getEnd()))
                    throw invalid("作息配置时间无效");
            }
        }
        void semester(Object value) throws Exception {
            if (value == null || str(value).isEmpty()) return;
            String s = str(value).trim().replace('/', '-');
            LocalDate date;
            try { date = LocalDate.parse(s, DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(java.time.format.ResolverStyle.STRICT)); }
            catch (DateTimeParseException ex) { throw invalid("学期开始日期无效：" + s); }
            if (semester != null && !semester.equals(date)) throw invalid("存在冲突的学期开始日期");
            semester = date;
        }
        void record(Map<String, Object> row, String where) throws Exception {
            if (++sourceCount > MAX_COURSES) throw invalid("原始课程记录超过500条");
            try { addRecord(row, this); }
            catch (Exception ex) { throw invalid(where + "：" + ex.getMessage()); }
        }
    }

    private static List<Object> wakeupLines(String text) {
        String[] raw = text.split("\\r?\\n");
        List<String> nonempty = new ArrayList<String>();
        for (String line : raw) if (!line.trim().isEmpty()) nonempty.add(line.trim());
        if (nonempty.size() < 5 || nonempty.size() > 7) return null;
        int offset = nonempty.size() - 5;
        List<Object> parsed = new ArrayList<Object>();
        try {
            for (int i = offset; i < nonempty.size(); i++) parsed.add(new Json(nonempty.get(i)).read());
            if (!(parsed.get(0) instanceof Map) || !(parsed.get(1) instanceof List)
                    || !(parsed.get(2) instanceof Map) || !(parsed.get(3) instanceof List)
                    || !(parsed.get(4) instanceof List)) return null;
            Map<String, Object> table = map(parsed.get(2));
            if (!has(table, "startDate", "tableName", "maxWeek", "timeTable", "type", "id")) return null;
            for (int i = 0; i < offset; i++) {
                String header = nonempty.get(i);
                if (!header.toLowerCase(Locale.ROOT).contains("wakeup") && !header.matches("[0-9.]+")) return null;
            }
            return parsed;
        } catch (Exception ex) { return null; }
    }

    private static void readWakeup(List<Object> lines, State s) throws Exception {
        readTimes(list(lines.get(1)), s);
        Map<String, Object> table = map(lines.get(2));
        s.semester(first(table, "startDate", "semester", "semesterStart"));
        List<Object> bases = list(lines.get(3));
        List<Object> details = list(lines.get(4));
        if (bases.size() > MAX_COURSES || details.size() > MAX_COURSES) throw invalid("WakeUp课程超过500条");
        Map<String, Map<String, Object>> byId = new LinkedHashMap<String, Map<String, Object>>();
        for (Object b : bases) {
            Map<String, Object> base = map(b);
            String id = required(base, "id");
            if (byId.containsKey(id)) throw invalid("WakeUp课程基础表id重复：" + id);
            byId.put(id, base);
        }
        int n = 0;
        for (Object d : details) {
            Map<String, Object> detail = map(d);
            String id = required(detail, "id", "courseId");
            Map<String, Object> base = byId.get(id);
            if (base == null) throw invalid("WakeUp课程明细没有对应基础信息：" + id);
            Map<String, Object> row = new LinkedHashMap<String, Object>(base);
            row.putAll(detail);
            row.put("name", first(base, "courseName", "name"));
            Object ownTime = detail.get("ownTime");
            if (ownTime != null && !(ownTime instanceof Boolean)) throw invalid("WakeUp ownTime必须为布尔值");
            if (!Boolean.TRUE.equals(ownTime)) {
                row.remove("startTime"); row.remove("endTime");
            } else if (hours(detail.get("startTime"), detail.get("endTime")) == null) {
                throw invalid("WakeUp自定义时间为空");
            }
            s.record(row, "WakeUp第" + (++n) + "条");
        }
    }

    private static void readJson(Object root, State s) throws Exception {
        List<Object> rows;
        if (root instanceof List) {
            rows = list(root);
        } else if (root instanceof Map) {
            Map<String, Object> obj = map(root);
            if (obj.containsKey("requireExactTimes")) {
                if (!(obj.get("requireExactTimes") instanceof Boolean)) throw invalid("requireExactTimes必须为布尔值");
                s.requireExactTimes = Boolean.TRUE.equals(obj.get("requireExactTimes"));
            }
            s.semester(first(obj, "semester", "semesterStart", "startDate"));
            Object timeList = first(obj, "timeList", "times", "timeDetails");
            if (timeList != null) readTimes(list(timeList), s);
            Object warnings = obj.get("warnings");
            if (warnings != null) {
                for (Object w : list(warnings)) {
                    if (!(w instanceof String)) throw invalid("warnings必须为字符串数组");
                    String warning = str(w).trim();
                    if (warning.length() > 1000) throw invalid("warning过长");
                    if (!warning.isEmpty()) s.warnings.add(warning);
                    if (s.warnings.size() > 100) throw invalid("warnings超过100条");
                }
            }
            Object courses = first(obj, "courses", "courseList", "data");
            if (courses == null && has(obj, "courseName", "name")) {
                rows = new ArrayList<Object>(); rows.add(obj);
            } else if (courses instanceof List) {
                rows = list(courses);
            } else if (courses instanceof Map) {
                Map<String, Object> nested = map(courses);
                s.semester(first(nested, "semester", "semesterStart", "startDate"));
                if (first(nested, "timeList", "times") != null) readTimes(list(first(nested, "timeList", "times")), s);
                rows = list(first(nested, "courses", "courseList"));
            } else throw invalid("JSON未包含课程数组");
        } else throw invalid("JSON根节点必须为对象或数组");
        if (rows.isEmpty()) {
            StringBuilder reason = new StringBuilder("课程数组为空");
            int count = 0;
            for (String warning : s.warnings) {
                if (count++ == 6) break;
                reason.append(count == 1 ? "：" : "；").append(warning);
            }
            if (s.warnings.size() > 6) {
                String last = null;
                for (String warning : s.warnings) last = warning;
                reason.append("；另有").append(s.warnings.size() - 6).append("条提示");
                if (last != null) reason.append("；").append(last);
            }
            throw invalid(reason.toString());
        }
        if (rows.size() > MAX_COURSES) throw invalid("原始课程记录超过500条");
        int n = 0;
        for (Object row : rows) s.record(map(row), "第" + (++n) + "条课程");
    }

    private static void readTimes(List<Object> rows, State s) throws Exception {
        if (rows.size() > MAX_NODE) throw invalid("timeList超过100节");
        int index = 0;
        for (Object value : rows) {
            Map<String, Object> row = map(value);
            Object nodeValue = first(row, "node", "number", "startNode");
            int node = nodeValue == null ? ++index : integer(nodeValue, "timeList节次", 1, MAX_NODE);
            index = node;
            Hours hours = hours(first(row, "startTime", "start"), first(row, "endTime", "end"));
            if (hours == null) throw invalid("timeList缺少起止时间");
            Hours old = s.times.put(node, hours);
            if (old != null && (!old.getStart().equals(hours.getStart()) || !old.getEnd().equals(hours.getEnd())))
                throw invalid("timeList节次重复且时间冲突：" + node);
        }
    }

    private static void addRecord(Map<String, Object> row, State s) throws Exception {
        String name = required(row, "courseName", "name").trim();
        String teacher = CourseDeduplicator.cleanTeacher(optional(row, "teacher", "instructor"));
        String room = location(row);
        checkText(name, "课程名称", 200); checkText(teacher, "教师", 200); checkText(room, "教室", 300);
        DayOfWeek day = day(first(row, "day", "dayOfWeek", "weekday"));
        BitSet weeks = weeks(row);
        Hours custom = null;
        Object c = row.get("custom");
        if (c != null) {
            Map<String, Object> time = map(c);
            custom = hours(first(time, "start", "startTime"), first(time, "end", "endTime"));
            if (custom == null) throw invalid("custom缺少起止时间");
        }
        Hours explicit = hours(first(row, "start", "startTime"), first(row, "end", "endTime"));
        if (custom != null && explicit != null && (!custom.getStart().equals(explicit.getStart()) || !custom.getEnd().equals(explicit.getEnd())))
            throw invalid("custom与课程起止时间冲突");
        if (explicit != null) custom = explicit;
        Object slotValue = row.get("slot");
        Object nodeValue = first(row, "startNode", "node");
        int slot;
        int startNode = 0;
        int step = 0;
        if (slotValue != null) {
            slot = integer(slotValue, "slot", 0, s.periods.size() - 1);
            if (nodeValue != null) {
                startNode = integer(nodeValue, "startNode", 1, MAX_NODE);
                if ((startNode - 1) / 2 != slot) throw invalid("slot与startNode冲突");
            }
        } else if (nodeValue != null) {
            startNode = integer(nodeValue, "startNode", 1, MAX_NODE);
            slot = Math.min((startNode - 1) / 2, s.periods.size() - 1);
        } else if (custom != null) {
            slot = slotFor(custom.getStart(), s.periods);
        } else throw invalid("缺少slot、startNode或准确起止时间");
        if (startNode > 0) {
            Object stepValue = row.get("step");
            Object endValue = row.get("endNode");
            if (stepValue != null) step = integer(stepValue, "step", 1, MAX_NODE);
            if (endValue != null) {
                int endNode = integer(endValue, "endNode", startNode, MAX_NODE);
                if (step > 0 && endNode - startNode + 1 != step) throw invalid("step与endNode冲突");
                step = endNode - startNode + 1;
            }
            if (step == 0) throw invalid("缺少节数step");
            int endNode = startNode + step - 1;
            if (endNode > MAX_NODE) throw invalid("结束节次超过100");
            if (custom == null && !s.times.isEmpty()) {
                Hours first = s.times.get(startNode), last = s.times.get(endNode);
                LocalTime previousEnd = null;
                boolean complete = first != null && last != null;
                for (int node = startNode; node <= endNode; node++) {
                    Hours t = s.times.get(node);
                    if (t == null) { complete = false; continue; }
                    if (previousEnd != null && t.getStart().isBefore(previousEnd)) throw invalid("学校作息时段交叠或倒序");
                    previousEnd = t.getEnd();
                }
                if (complete) custom = new Hours(first.getStart(), last.getEnd());
            }
            if (custom == null && (s.requireExactTimes || !s.times.isEmpty() || endNode > s.periods.size() * 2)) {
                s.missing.add(new MissingTime(name, s.sourceCount - 1, startNode, endNode));
                return;
            }
            if (custom == null && (startNode % 2 == 0 || step != 2 || endNode > s.periods.size() * 2)) {
                custom = new Hours(s.periods.get(slot).getStart(), s.periods.get((endNode - 1) / 2).getEnd());
                s.warnings.add("课程“" + name + "”第" + startNode + "–" + endNode + "节按双节作息边界近似，必须核对起止时间");
            } else if (custom == null) {
                s.warnings.add("课程“" + name + "”未提供timeList，已按本App第" + startNode + "–" + endNode + "节作息映射，需核对时间");
            }
        }
        if (custom == null && slotValue == null && startNode == 0) throw invalid("无法确定课程时间");
        int from = weeks.nextSetBit(1);
        while (from >= 0) {
            int to = from;
            while (to < MAX_WEEK && weeks.get(to + 1)) to++;
            if (s.courses.size() >= MAX_COURSES) throw invalid("拆分周次后课程超过500条");
            s.courses.add(new Course(CourseDeduplicator.importId(startNode, startNode > 0 ? startNode + step - 1 : 0,
                    custom != null && !(explicit == null && c == null && s.times.isEmpty() && startNode > 0
                    && (startNode % 2 == 0 || step != 2)), s.courses.size() + 1), name, teacher, room, day, slot, from, to, custom, false));
            from = weeks.nextSetBit(to + 1);
        }
    }

    private static int slotFor(LocalTime start, List<Hours> periods) {
        int best = 0;
        for (int i = 0; i < periods.size(); i++) if (!start.isBefore(periods.get(i).getStart())) best = i;
        return best;
    }

    private static BitSet weeks(Map<String, Object> row) throws Exception {
        int type = type(row.get("type"));
        Object weekText = first(row, "weekText", "weeks", "week");
        BitSet selected = null;
        if (weekText instanceof List) {
            selected = new BitSet(MAX_WEEK + 1);
            for (Object w : list(weekText)) selected.set(integer(w, "周次", 1, MAX_WEEK));
        } else if (weekText != null && !str(weekText).trim().isEmpty()) {
            selected = weekText(str(weekText), type);
        }
        Object fromValue = first(row, "startWeek", "fromWeek", "from");
        Object toValue = first(row, "endWeek", "toWeek", "to");
        if ((fromValue == null) != (toValue == null)) throw invalid("周次范围缺少起点或终点");
        if (fromValue != null) {
            int from = integer(fromValue, "开始周", 1, MAX_WEEK);
            int to = integer(toValue, "结束周", from, MAX_WEEK);
            if (selected == null) {
                selected = new BitSet(MAX_WEEK + 1);
                for (int w = from; w <= to; w++) if (from == to || type == 0 || w % 2 == (type == 1 ? 1 : 0)) selected.set(w);
            } else if (selected.nextSetBit(1) < from || selected.length() - 1 > to) throw invalid("weekText与周次范围冲突");
        }
        if (selected == null || selected.isEmpty()) throw invalid("缺少有效周次，或单双周筛选后为空");
        if (weekText instanceof List && type != 0 && selected.cardinality() > 1) {
            for (int w = selected.nextSetBit(1); w >= 0; w = selected.nextSetBit(w + 1))
                if (w % 2 != (type == 1 ? 1 : 0)) selected.clear(w);
            if (selected.isEmpty()) throw invalid("单双周筛选后为空");
        }
        return selected;
    }

    private static BitSet weekText(String text, int defaultType) throws Exception {
        if (text.length() > 1000) throw invalid("周次文本过长");
        String normalized = text.trim().replace('，', ',').replace('；', ';').replace('、', ',')
                .replace('－', '-').replace('—', '-').replace('–', '-').replace('～', '~').replace('（', '(').replace('）', ')')
                .replace('[', '(').replace(']', ')').replace('【', '(').replace('】', ')').replace('｛', '(').replace('｝', ')');
        BitSet weeks = new BitSet(MAX_WEEK + 1);
        String[] chunks = normalized.split("[;,]", -1);
        int globalType = defaultType;
        if (normalized.matches(".*[单雙双].*") && normalized.lastIndexOf('(') > normalized.lastIndexOf(',')) {
            String suffix = normalized.substring(normalized.lastIndexOf('('));
            String beforeLastChunk = normalized.substring(0, Math.max(0, Math.max(normalized.lastIndexOf(','), normalized.lastIndexOf(';'))));
            if (suffix.matches("\\((?:单|单周|双|双周|雙|雙周)\\)") && !beforeLastChunk.contains("周")) {
                if (normalized.substring(0, normalized.lastIndexOf('(')).replace("(周)", "").indexOf('(') < 0)
                    globalType = suffix.contains("单") ? 1 : 2;
            }
        }
        for (String chunk : chunks) {
            int parity = globalType;
            boolean odd = chunk.contains("单"), even = chunk.contains("双") || chunk.contains("雙");
            if (odd && even) throw invalid("周次同时标记单双周");
            if ((odd && defaultType == 2) || (even && defaultType == 1)) throw invalid("weekText与单双周type冲突");
            if (odd || even) parity = odd ? 1 : 2;
            String numbers = chunk.replaceAll("第|周次|周|单|双|雙|\\(|\\)|\\s", "");
            Matcher m = WEEK_RANGE.matcher(numbers);
            if (!m.matches()) throw invalid("无法识别周次：" + text);
            int from = integer(m.group(1), "周次", 1, MAX_WEEK);
            int to = m.group(2) == null ? from : integer(m.group(2), "结束周", from, MAX_WEEK);
            for (int w = from; w <= to; w++) if (from == to || parity == 0 || w % 2 == (parity == 1 ? 1 : 0)) weeks.set(w);
        }
        return weeks;
    }

    private static int type(Object value) throws Exception {
        if (value == null || str(value).trim().isEmpty()) return 0;
        String v = str(value).trim().toLowerCase(Locale.ROOT);
        if (v.equals("0") || v.equals("每周") || v.equals("全部") || v.equals("all")) return 0;
        if (v.equals("1") || v.equals("单") || v.equals("单周") || v.equals("odd")) return 1;
        if (v.equals("2") || v.equals("双") || v.equals("双周") || v.equals("even")) return 2;
        throw invalid("单双周type无效：" + v);
    }

    private static DayOfWeek day(Object value) throws Exception {
        if (value == null) throw invalid("缺少星期day");
        String v = str(value).trim().toUpperCase(Locale.ROOT);
        if (v.matches("[1-7]")) return DayOfWeek.of(Integer.parseInt(v));
        String[] english = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"};
        String[] shortDay = {"MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"};
        for (int i = 0; i < english.length; i++) if (v.equals(english[i]) || v.equals(shortDay[i])) return DayOfWeek.of(i + 1);
        v = v.replace("星期", "").replace("礼拜", "").replace("周", "");
        int index = "一二三四五六日".indexOf(v);
        if (v.length() == 1 && index >= 0) return DayOfWeek.of(index + 1);
        if (v.equals("天")) return DayOfWeek.SUNDAY;
        throw invalid("星期无效：" + str(value));
    }

    private static Hours hours(Object start, Object end) throws Exception {
        boolean a = start != null && !str(start).trim().isEmpty();
        boolean b = end != null && !str(end).trim().isEmpty();
        if (!a && !b) return null;
        if (!a || !b) throw invalid("起止时间不完整");
        LocalTime from = clock(str(start)), to = clock(str(end));
        if (!from.isBefore(to)) throw invalid("结束时间必须晚于开始时间");
        return new Hours(from, to);
    }

    private static LocalTime clock(String value) throws Exception {
        Matcher m = CLOCK.matcher(value.trim());
        if (!m.matches()) throw invalid("时间格式无效：" + value);
        try { return LocalTime.of(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), m.group(3) == null ? 0 : Integer.parseInt(m.group(3))); }
        catch (RuntimeException ex) { throw invalid("时间无效：" + value); }
    }

    private static void readCsv(String text, State s) throws Exception {
        List<List<String>> records = csv(text);
        if (records.size() < 2) throw invalid("未识别到带表头的CSV课程");
        List<String> headers = records.get(0);
        List<String> mapped = new ArrayList<String>();
        Set<String> fields = new LinkedHashSet<String>();
        for (String h : headers) {
            String field = header(h);
            if (field != null && !fields.add(field)) throw invalid("CSV表头字段重复：" + h);
            mapped.add(field);
        }
        if (!fields.contains("name") || !fields.contains("day")) throw invalid("CSV表头必须包含课程名称和星期");
        for (int i = 1; i < records.size(); i++) {
            List<String> values = records.get(i);
            if (values.size() == 1 && values.get(0).trim().isEmpty()) continue;
            if (values.size() != headers.size()) throw invalid("CSV第" + (i + 1) + "行列数与表头不一致");
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            for (int j = 0; j < mapped.size(); j++) {
                String field = mapped.get(j), value = values.get(j).trim();
                if (field == null || value.isEmpty()) continue;
                if (field.equals("nodes")) {
                    Matcher m = NODE_RANGE.matcher(value.replace('－', '-').replace('—', '-').replace('–', '-'));
                    if (!m.matches()) throw invalid("CSV第" + (i + 1) + "行节次无效");
                    row.put("startNode", m.group(1));
                    row.put("step", String.valueOf(m.group(2) == null ? 1 : integer(m.group(2), "结束节次", 1, MAX_NODE) - Integer.parseInt(m.group(1)) + 1));
                } else row.put(field, value);
            }
            s.record(row, "CSV第" + (i + 1) + "行");
        }
    }

    private static String header(String raw) {
        String h = raw.trim().replace("\ufeff", "").replaceAll("[ _\\-]", "").toLowerCase(Locale.ROOT);
        String[][] names = {
            {"name", "name", "coursename", "课程", "课程名", "课程名称"},
            {"teacher", "teacher", "instructor", "教师", "老师", "任课教师", "授课教师"},
            {"room", "room", "classroom", "location", "address", "classroomname", "roomname", "teachingplace", "教室", "地点", "地址", "上课地点", "上课地址", "教学场地"},
            {"day", "day", "dayofweek", "weekday", "星期", "周几", "星期几"},
            {"slot", "slot", "时段索引"}, {"startNode", "startnode", "node", "开始节", "开始节次", "起始节次"},
            {"endNode", "endnode", "结束节", "结束节次"}, {"step", "step", "节数", "持续节数"},
            {"nodes", "nodes", "sections", "节次", "上课节次"},
            {"startWeek", "startweek", "fromweek", "from", "开始周", "起始周"},
            {"endWeek", "endweek", "toweek", "to", "结束周"},
            {"weekText", "weektext", "weeks", "week", "周次", "上课周次"},
            {"type", "type", "单双周", "周类型"},
            {"start", "start", "starttime", "开始时间", "上课时间"},
            {"end", "end", "endtime", "结束时间", "下课时间"}
        };
        for (String[] aliases : names) for (int i = 1; i < aliases.length; i++) if (h.equals(aliases[i])) return aliases[0];
        return null;
    }

    private static List<List<String>> csv(String text) throws Exception {
        List<List<String>> rows = new ArrayList<List<String>>();
        List<String> row = new ArrayList<String>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false, closed = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '"') { cell.append('"'); i++; }
                    else { quoted = false; closed = true; }
                } else cell.append(c);
            } else if (c == '"') {
                if (cell.length() != 0 || closed) throw invalid("CSV引号位置无效");
                quoted = true;
            } else if (c == ',' || c == '\r' || c == '\n') {
                row.add(cell.toString()); cell.setLength(0); closed = false;
                if (c != ',') {
                    if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                    rows.add(row); row = new ArrayList<String>();
                    if (rows.size() > MAX_COURSES + 2) throw invalid("CSV记录超过500条");
                }
            } else {
                if (closed && !Character.isWhitespace(c)) throw invalid("CSV闭合引号后存在额外字符");
                if (!closed) cell.append(c);
            }
        }
        if (quoted) throw invalid("CSV引号未闭合");
        if (cell.length() > 0 || !row.isEmpty() || closed) { row.add(cell.toString()); rows.add(row); }
        return rows;
    }

    private static String location(Map<String, Object> row) throws Exception {
        String[] aliases = {"room", "classroom", "location", "address", "classroomName", "roomName", "teachingPlace", "教室", "地点", "地址", "上课地点", "上课地址", "教学场地"};
        for (String alias : aliases) {
            Object value = row.get(alias);
            if (value != null && !scalar(value).trim().isEmpty()) return scalar(value).trim();
        }
        Object metadata = row.get("metadata");
        if (metadata instanceof Map) {
            Map<String, Object> details = map(metadata);
            for (String alias : aliases) {
                Object value = details.get(alias);
                if (value != null && !scalar(value).trim().isEmpty()) return scalar(value).trim();
            }
        }
        return "";
    }

    private static String required(Map<String, Object> row, String... names) throws Exception {
        Object value = first(row, names);
        if (value == null || str(value).trim().isEmpty()) throw invalid("缺少" + names[0]);
        return scalar(value);
    }
    private static String optional(Map<String, Object> row, String... names) throws Exception {
        Object value = first(row, names); return value == null ? "" : scalar(value);
    }
    private static Object first(Map<String, Object> row, String... names) {
        for (String name : names) if (row.containsKey(name) && row.get(name) != null) return row.get(name);
        return null;
    }
    private static boolean has(Map<String, Object> row, String... names) { return first(row, names) != null; }
    private static String str(Object value) { return value == null ? "" : String.valueOf(value); }
    private static String scalar(Object value) throws Exception {
        if (!(value instanceof String) && !(value instanceof Number)) throw invalid("字段必须为文本或数字");
        return str(value);
    }
    @SuppressWarnings("unchecked") private static Map<String, Object> map(Object value) throws Exception {
        if (!(value instanceof Map)) throw invalid("记录必须为JSON对象");
        return (Map<String, Object>) value;
    }
    @SuppressWarnings("unchecked") private static List<Object> list(Object value) throws Exception {
        if (!(value instanceof List)) throw invalid("字段必须为JSON数组");
        return (List<Object>) value;
    }
    private static int integer(Object value, String field, int min, int max) throws Exception {
        String text = scalar(value).trim();
        if (!text.matches("-?\\d{1,9}")) throw invalid(field + "必须为整数");
        int n;
        try { n = Integer.parseInt(text); } catch (NumberFormatException ex) { throw invalid(field + "无效"); }
        if (n < min || n > max) throw invalid(field + "超出范围" + min + "–" + max);
        return n;
    }
    private static void checkText(String text, String field, int max) throws Exception {
        if (text.length() > max || text.indexOf('\u0000') >= 0) throw invalid(field + "过长或包含无效字符");
    }
    private static Exception invalid(String message) { return new Exception(message); }

    private static final class Json {
        final String text;
        int pos;
        int nodes;
        Json(String text) { this.text = text; }
        Object read() throws Exception {
            Object value = value(0); space();
            if (pos != text.length()) throw error("JSON末尾有额外内容");
            return value;
        }
        Object value(int depth) throws Exception {
            if (depth > 64 || ++nodes > 100000) throw error("JSON嵌套或节点过多");
            space(); if (pos >= text.length()) throw error("JSON不完整");
            char c = text.charAt(pos);
            if (c == '"') return string();
            if (c == '{') {
                pos++; Map<String, Object> m = new LinkedHashMap<String, Object>(); space();
                if (take('}')) return m;
                do {
                    space(); if (pos >= text.length() || text.charAt(pos) != '"') throw error("JSON对象键必须有引号");
                    String k = string(); space(); expect(':');
                    if (m.containsKey(k)) throw error("JSON对象键重复：" + k);
                    m.put(k, value(depth + 1)); space();
                    if (take('}')) return m;
                    expect(',');
                } while (true);
            }
            if (c == '[') {
                pos++; List<Object> a = new ArrayList<Object>(); space();
                if (take(']')) return a;
                do { a.add(value(depth + 1)); space(); if (take(']')) return a; expect(','); } while (true);
            }
            if (text.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (text.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (text.startsWith("null", pos)) { pos += 4; return null; }
            int start = pos;
            if (take('-') && pos >= text.length()) throw error("JSON数字不完整");
            if (take('0')) {
                if (pos < text.length() && Character.isDigit(text.charAt(pos))) throw error("JSON数字前导零");
            } else {
                int digits = pos;
                while (pos < text.length() && text.charAt(pos) >= '0' && text.charAt(pos) <= '9') pos++;
                if (digits == pos) throw error("JSON值无效");
            }
            if (take('.')) { int digits = pos; while (pos < text.length() && Character.isDigit(text.charAt(pos))) pos++; if (digits == pos) throw error("JSON小数无效"); }
            if (pos < text.length() && (text.charAt(pos) == 'e' || text.charAt(pos) == 'E')) {
                pos++; if (pos < text.length() && (text.charAt(pos) == '+' || text.charAt(pos) == '-')) pos++;
                int digits = pos; while (pos < text.length() && Character.isDigit(text.charAt(pos))) pos++;
                if (digits == pos) throw error("JSON指数无效");
            }
            try { return new BigDecimal(text.substring(start, pos)); } catch (NumberFormatException ex) { throw error("JSON数字无效"); }
        }
        String string() throws Exception {
            expect('"'); StringBuilder b = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') return b.toString();
                if (c < 32) throw error("JSON字符串含未转义控制字符");
                if (c == '\\') {
                    if (pos >= text.length()) throw error("JSON转义不完整");
                    char escape = text.charAt(pos++);
                    if (escape == '"' || escape == '\\' || escape == '/') b.append(escape);
                    else if (escape == 'b') b.append('\b'); else if (escape == 'f') b.append('\f');
                    else if (escape == 'n') b.append('\n'); else if (escape == 'r') b.append('\r'); else if (escape == 't') b.append('\t');
                    else if (escape == 'u') {
                        if (pos + 4 > text.length()) throw error("JSON Unicode不完整");
                        String hex = text.substring(pos, pos + 4);
                        if (!hex.matches("[0-9a-fA-F]{4}")) throw error("JSON Unicode无效");
                        b.append((char) Integer.parseInt(hex, 16)); pos += 4;
                    } else throw error("JSON转义无效");
                } else b.append(c);
            }
            throw error("JSON字符串未闭合");
        }
        void space() { while (pos < text.length() && (text.charAt(pos) == ' ' || text.charAt(pos) == '\t' || text.charAt(pos) == '\r' || text.charAt(pos) == '\n')) pos++; }
        boolean take(char c) { if (pos < text.length() && text.charAt(pos) == c) { pos++; return true; } return false; }
        void expect(char c) throws Exception { if (!take(c)) throw error("JSON缺少" + c); }
        Exception error(String message) { return invalid(message + "（位置" + (pos + 1) + "）"); }
    }

    public static String extractionScript() {
        return
            "(function () {\n" +
            "  'use strict';\n" +
            "  var courses = [], warnings = [], seen = Object.create(null), documents = [], textCache = new WeakMap(), ownTextCache = new WeakMap();\n" +
            "  var budget = 0, visited = 0, tableCount = 0, cellCount = 0, frameCount = 0, recognizedCount = 0;\n" +
            "  var tablesToParse = [], schoolTimes = [], timeList = [];\n" +
            "  function warn(message) { if (warnings.length < 100 && warnings.indexOf(message) < 0) warnings.push(message); }\n" +
            "  function bytes(value) {\n" +
            "    var size = 0;\n" +
            "    for (var i = 0; i < value.length; i++) {\n" +
            "      var c = value.charCodeAt(i);\n" +
            "      if (c < 128) size++; else if (c < 2048) size += 2;\n" +
            "      else if (c >= 55296 && c <= 56319 && i + 1 < value.length && value.charCodeAt(i + 1) >= 56320 && value.charCodeAt(i + 1) <= 57343) { size += 4; i++; }\n" +
            "      else size += 3;\n" +
            "    }\n" +
            "    return size;\n" +
            "  }\n" +
            "  function text(node, depth, own) {\n" +
            "    if (!node) return '';\n" +
            "    var cache = own ? ownTextCache : textCache;\n" +
            "    if (cache.has(node)) return cache.get(node);\n" +
            "    if (++visited > 100000 || (depth || 0) > 128) throw new Error('课表节点或嵌套超过总预算');\n" +
            "    var result = '';\n" +
            "    if (node.nodeType === 3) {\n" +
            "      result = node.nodeValue || ''; if (!textCache.has(node) && !ownTextCache.has(node)) budget += bytes(result);\n" +
            "      if (budget > 2097152) throw new Error('表格文本超过2MB总预算');\n" +
            "    } else if (node.nodeType === 1) {\n" +
            "      var tag = node.tagName.toUpperCase();\n" +
            "      if (tag === 'LI' && /(?:^|\\s)qz-toolitiplists(?:\\s|$)/.test(node.getAttribute('class') || '')) result = '';\n" +
            "      if (/^(INPUT|TEXTAREA|SELECT|OPTION|BUTTON|SCRIPT|STYLE|NOSCRIPT|TEMPLATE|TABLE)$/.test(tag)) return '';\n" +
            "      if (tag === 'BR' || tag === 'HR') return tag === 'HR' ? '\\n---\\n' : '\\n';\n" +
            "      var children = node.childNodes || [];\n" +
            "      for (var i = 0; i < children.length; i++) {\n" +
            "        var child = children[i];\n" +
            "        if (own && child.nodeType === 1 && /(?:^|\\s)kbcontent(?:\\s|$)/.test(child.getAttribute('class') || '')) continue;\n" +
            "        result += text(child, (depth || 0) + 1, own);\n" +
            "      }\n" +
            "      var title = normalize(node.getAttribute('title') || '').replace(/[:：]$/, '');\n" +
            "      if (/(?:^|\\s)qz-tooltipContent-title(?:\\s|$)/.test(node.getAttribute('class') || '')) title = '课程名称';\n" +
            "      var bitmap=node.getAttribute('zc')||'';if(/^[01]{1,60}$/.test(bitmap)){var marked=[];for(var wi=0;wi<bitmap.length;wi++)if(bitmap.charAt(wi)==='1')marked.push(wi+1);if(marked.length)result+='\\n周次：'+marked.join('周,')+'周\\n';}\n" +
            "      if (/^(学分|学时|总学时|课程学分|课程性质|课程属性|课程类别|通知单编号|网课群号)$/.test(title)) result = '';\n" +
            "      if(/^(?:分组|教学班|教学班号|班级|行政班|上课班级|班号)$/.test(title))title='班级';\n" +
            "      if(title==='选课人数'){var rows=result.split(/\\n+/).map(clean).filter(Boolean),parts=[];for(var ri=0;ri<rows.length;ri++)if(weeks(rows[ri]).length||/\\[[^\\]]*节\\]/.test(rows[ri]))parts.push(rows[ri]);if(parts.length){result=parts.join('\\n');title='周次';}else result='';}\n" +
            "      var visible = clean(result), fullName = clean(title).replace(/^(?:课程名称|课程名|课程)\\s*[:：]\\s*/, '');\n" +
            "      if (/(?:\\.{3}|…)$/.test(visible) && fullName.indexOf(visible.replace(/(?:\\.{3}|…)$/, '').trim()) === 0 && fullName.length > visible.length) result = fullName;\n" +
            "      if (/^(课程名称|课程名|课程|老师|教师|任课教师|授课教师|教室|上课地点|地点|地址|上课地址|教学场地|班级|分组|教学班|教学班号|行政班|上课班级|班号|上课周次|周次|周次\\(节次\\)|节次|上课节次)$/.test(title)) {\n" +
            "        var label = /^(老师|教师|任课教师|授课教师)$/.test(title) ? '教师' : /^(教室|上课地点|地点|地址|上课地址|教学场地)$/.test(title) ? '教室' : /^(班级|分组|教学班|教学班号|行政班|上课班级|班号)$/.test(title) ? '班级' : /^(上课周次|周次|周次\\(节次\\))$/.test(title) ? '周次' : /^(节次|上课节次)$/.test(title) ? '节次' : title;\n" +
            "        result = '\\n' + label + '：' + result + '\\n';\n" +
            "      } else if (/^(DIV|P|LI|TR|H[1-6])$/.test(tag)||/(?:^|\\s)qz-tooltipContent-detailitem(?:\\s|$)/.test(node.getAttribute('class')||'')) result = '\\n' + result + '\\n';\n" +
            "    }\n" +
            "    cache.set(node, result);\n" +
            "    return result;\n" +
            "  }\n" +
            "  function clean(value) { return value.replace(/[\\u200b-\\u200f\\u202a-\\u202e\\u2060-\\u206f\\ufeff]/g, '').replace(/\\u00a0/g, ' ').replace(/\\r/g, '').trim(); }\n" +
            "  function identity(value, compact) {\n" +
            "    var v = clean(value); if (v.normalize) v = v.normalize('NFKC');\n" +
            "    return compact ? v.replace(/\\s+/g, '') : v.replace(/\\s+/g, ' ');\n" +
            "  }\n" +
            "  function normalize(value) { return clean(value).replace(/[–—－]/g, '-').replace(/～/g, '~').replace(/：/g, ':').replace(/（/g, '(').replace(/）/g, ')').replace(/【/g, '[').replace(/】/g, ']').replace(/单双周/g,'周'); }\n" +
            "  function weekday(value) {\n" +
            "    var v = clean(value), match = /^(?:星期|周|礼拜)([一二三四五六日天])(?:\\s|[（(]|$)/.exec(v);\n" +
            "    if (match) return match[1] === '天' ? 7 : '一二三四五六日'.indexOf(match[1]) + 1;\n" +
            "    var english = /^(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday|Mon|Tue|Wed|Thu|Fri|Sat|Sun)(?:\\s|$)/i.exec(v);\n" +
            "    return english ? ['mon','tue','wed','thu','fri','sat','sun'].indexOf(english[1].slice(0, 3).toLowerCase()) + 1 : 0;\n" +
            "  }\n" +
            "  function nodeList(value) {\n" +
            "    var v = value.replace(/\\s/g, ''), m = /^(\\d{1,3})(?:([-~至到])(\\d{1,3})|((?:[,，、]\\d{1,3})+))?$/.exec(v);\n" +
            "    if (!m) return null;\n" +
            "    var a = +m[1], b = m[3] ? +m[3] : a;\n" +
            "    if (m[4]) {\n" +
            "      var values = v.split(/[,，、]/).map(Number);\n" +
            "      for (var i = 1; i < values.length; i++) if (values[i] !== values[i - 1] + 1) return null;\n" +
            "      b = values[values.length - 1];\n" +
            "    }\n" +
            "    return a >= 1 && b >= a && b <= 100 ? {from:a,to:b} : null;\n" +
            "  }\n" +
            "  function nodes(value, allowBare) {\n" +
            "    var normalized=normalize(value), explicit=/^(?:(?:上午|下午|晚上|晚间|早晨|中午)\\s*)?节次\\s*[:：]/.test(normalized), v=normalized.replace(/^(?:(?:上午|下午|晚上|晚间|早晨|中午)\\s*)?(?:节次\\s*[:：]?\\s*)?/, '').replace(/第([一二三四五六七八九十])节/, function (_, n) { return '第' + ('一二三四五六七八九十'.indexOf(n) + 1) + '节'; });\n" +
            "    var m = /^(?:第\\s*)?(\\d{1,3}(?:\\s*[-~至到,，、]\\s*\\d{1,3})*)\\s*(?:小节|节)?(?=\\s*(?:\\(|$)|\\s+\\d{1,2}[:：.．])/.exec(v);\n" +
            "    var marked=explicit || /(?:小节|节)(?=\\s*(?:\\(|$)|\\s+\\d{1,2}[:：.．])/.test(v) || /\\([^)]*小节\\)/.test(v) || /\\s+\\d{1,2}[:：.．]\\s*\\d{2}/.test(v);\n" +
            "    return m && (marked || allowBare && /^\\d{1,3}(?:\\s*[-~至到,，、]\\s*\\d{1,3})*$/.test(v)) ? nodeList(m[1]) : null;\n" +
            "  }\n" +
            "  function clock(value) {\n" +
            "    var m = /^(\\d{1,2})\\s*[:：.．]\\s*(\\d{2})$/.exec(clean(value));\n" +
            "    if (!m || +m[1] > 23 || +m[2] > 59) return null;\n" +
            "    return ('0' + (+m[1])).slice(-2) + ':' + m[2];\n" +
            "  }\n" +
            "  function timePairs(value) {\n" +
            "    var re = /(^|[^\\d:.．])(\\d{1,2}\\s*[:：.．]\\s*\\d{2})\\s*(?:[-~至到～–—－]|\\n)\\s*(\\d{1,2}\\s*[:：.．]\\s*\\d{2})(?![\\d:.．])/g, result = [], m;\n" +
            "    while ((m = re.exec(value))) {\n" +
            "      var start = clock(m[2]), end = clock(m[3]);\n" +
            "      if (start && end && start < end) result.push({start:start,end:end});\n" +
            "    }\n" +
            "    return result;\n" +
            "  }\n" +
            "  function times(value) { var pairs = timePairs(value); return pairs.length === 1 ? pairs[0] : null; }\n" +
            "  function saveTime(range, time) {\n" +
            "    if (!range || !time) return;\n" +
            "    for (var i = 0; i < schoolTimes.length; i++) {\n" +
            "      var old = schoolTimes[i];\n" +
            "      if (old.from === range.from && old.to === range.to) {\n" +
            "        if (old.start !== time.start || old.end !== time.end) { old.conflict = true; warn('学校第' + range.from + '-' + range.to + '节存在不同作息时间，需核对'); }\n" +
            "        return;\n" +
            "      }\n" +
            "    }\n" +
            "    schoolTimes.push({from:range.from,to:range.to,start:time.start,end:time.end});\n" +
            "  }\n" +
            "  function exactRange(range) {\n" +
            "    if (!range) return null;\n" +
            "    var solutions = [], checked = Object.create(null), attempts = 0;\n" +
            "    for (var direct = 0; direct < schoolTimes.length; direct++) {\n" +
            "      var conflict = schoolTimes[direct];\n" +
            "      if (conflict.conflict && conflict.from >= range.from && conflict.to <= range.to) return null;\n" +
            "    }\n" +
            "    function walk(node, start, end, depth) {\n" +
            "      if (depth > 100 || solutions.length > 1) return;\n" +
            "      var state = node + '/' + start + '/' + end;\n" +
            "      if (checked[state]) return;\n" +
            "      checked[state] = true;\n" +
            "      if (++attempts > 20000) throw new Error('学校作息时间组合超过总预算');\n" +
            "      if (node > range.to) {\n" +
            "        var key = start + '-' + end;\n" +
            "        if (!solutions.some(function (s) { return s.key === key; })) solutions.push({start:start,end:end,key:key});\n" +
            "        return;\n" +
            "      }\n" +
            "      for (var i = 0; i < schoolTimes.length; i++) {\n" +
            "        var t = schoolTimes[i];\n" +
            "        if (!t.conflict && t.from === node && t.to <= range.to && (!end || t.start >= end)) walk(t.to + 1, start || t.start, t.end, depth + 1);\n" +
            "      }\n" +
            "    }\n" +
            "    walk(range.from, null, null, 0);\n" +
            "    if (solutions.length === 1) return {start:solutions[0].start,end:solutions[0].end};\n" +
            "    if (solutions.length > 1) warn('学校第' + range.from + '-' + range.to + '节时间组合有冲突，需核对');\n" +
            "    return null;\n" +
            "  }\n" +
            "  function scanTimes(table) {\n" +
            "    var rows = table.rows, previous = [], scannedCells = 0;\n" +
            "    if (rows.length > 500) return;\n" +
            "    for (var ri = 0; ri < rows.length; ri++) {\n" +
            "      var cells = rows[ri].cells, range = null, conflict = false, joined = '', current = [], rowHasTimes = false;\n" +
            "      for(var ti=0;ti<cells.length;ti++)if(times(clean(text(cells[ti])))){rowHasTimes=true;break;}\n" +
            "      for (var ci = 0; ci < cells.length; ci++) {\n" +
            "        if (++scannedCells > 20000) throw new Error('学校作息单元格超过总预算');\n" +
            "        var v = clean(text(cells[ci]));\n" +
            "        if (v.length > 1000 || weeks(v).length) { current.push(null); continue; }\n" +
            "        joined += v + '\\n';\n" +
            "        var n = nodes(v,rowHasTimes), t = times(v);\n" +
            "        current.push(cells[ci].colSpan === 1 && !t ? n : null);\n" +
            "        if (previous.length === cells.length && previous.filter(Boolean).length >= 2 && previous[ci] && cells[ci].colSpan === 1 && t && !n) saveTime(previous[ci], t);\n" +
            "        if (n) {\n" +
            "          if (range && (range.from !== n.from || range.to !== n.to)) conflict = true;\n" +
            "          range = range || n;\n" +
            "          saveTime(n, t);\n" +
            "        }\n" +
            "      }\n" +
            "      if (range && !conflict) saveTime(range, times(joined));\n" +
            "      previous = current;\n" +
            "    }\n" +
            "  }\n" +
            "  function weeks(value) {\n" +
            "    var result = [], lines = normalize(value).split(/\\n/);\n" +
            "    var labeled = lines.filter(function (line) { return /^周次(?:\\(节次\\))?\\s*[:：]/.test(clean(line)); });\n" +
            "    if (labeled.length) lines = labeled;\n" +
            "    for (var i = 0; i < lines.length; i++) {\n" +
            "      if (/^(?:教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|上课地址|教学场地)\\s*[:：]/.test(clean(lines[i]))) continue;\n" +
            "      var labeledWeek=/^周次(?:\\(节次\\))?\\s*[:：]\\s*(.+)$/.exec(clean(lines[i]));\n" +
            "      if(labeledWeek&&!/周/.test(labeledWeek[1])){var literal=labeledWeek[1].replace(/\\[[^\\]]*节\\]/g,'').trim();if(/^\\d{1,2}(?:\\s*[-~至到,，、]\\s*\\d{1,2})*(?:\\s*\\([单双雙]\\))?$/.test(literal)){result.push(literal+'周');continue;}}\n" +
            "      var matches = lines[i].match(/(?:第\\s*)?\\d{1,2}(?:\\s*[-~至到]\\s*\\d{1,2})?(?:\\s*[,，、]\\s*\\d{1,2}(?:\\s*[-~至到]\\s*\\d{1,2})?)*\\s*(?:\\(\\s*(?:[单双雙]\\s*)?周\\s*\\)|[单双雙]?周)(?:\\s*\\(?\\s*[单双雙]\\s*周?\\s*\\)?)?/g) || [];\n" +
            "      result = result.concat(matches);\n" +
            "    }\n" +
            "    return result;\n" +
            "  }\n" +
            "  function bracketNodes(value) {\n" +
            "    var re = /\\[\\s*([^\\[\\]\\n]*?)\\s*节\\s*\\]/g, m, found = null;\n" +
            "    while ((m = re.exec(value))) {\n" +
            "      var next = nodeList(m[1]);\n" +
            "      if (!next || (found && (found.from !== next.from || found.to !== next.to))) return false;\n" +
            "      found = next;\n" +
            "    }\n" +
            "    return found;\n" +
            "  }\n" +
            "  function strongChunks(value) {\n" +
            "    var parts = normalize(value).split(/(?:\\n\\s*)?-{3,}[^\\S\\n]*(?:\\n|$)/), result = [];\n" +
            "    for (var pi = 0; pi < parts.length; pi++) {\n" +
            "      var lines = parts[pi].split(/\\n+/).map(clean).filter(Boolean), start = 0, previousWeek = -1;\n" +
            "      for (var li = 0; li < lines.length; li++) {\n" +
            "        if (li > start && /^(课程名称|课程名|课程)\\s*[:：]/.test(lines[li])) {\n" +
            "          if (lines.slice(start,li).some(function (v) { return weeks(v).length; })) { result.push(lines.slice(start,li).join('\\n')); start=li; previousWeek=-1; }\n" +
            "        }\n" +
            "        if (weeks(lines[li]).length) {\n" +
            "          if (previousWeek >= start) {\n" +
            "            var between = lines.slice(previousWeek+1,li), plain=[];\n" +
            "            for(var bi=0;bi<between.length;bi++)if(!/^(?:教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|周次|节次|时间|学分|学时|课程性质|课程属性)\\s*[:：]|^\\[.*节\\]$/.test(between[bi])&&!timePairs(between[bi]).length)plain.push(previousWeek+1+bi);\n" +
            "            if(plain.length>=3){var boundary=plain[plain.length-2];result.push(lines.slice(start,boundary).join('\\n'));start=boundary;}\n" +
            "          }\n" +
            "          previousWeek=li;\n" +
            "        }\n" +
            "      }\n" +
            "      if(start<lines.length)result.push(lines.slice(start).join('\\n'));\n" +
            "    }\n" +
            "    return result;\n" +
            "  }\n" +
            "  function hasCourseText(value) {\n" +
            "    var lines = value.split(/\\n+/).map(clean).filter(Boolean), name = false;\n" +
            "    for (var i = 0; i < lines.length; i++) {\n" +
            "      if (weeks(lines[i]).length) return name;\n" +
            "      if (!/^(?:教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|上课地址|教学场地|班级|分组|教学班|教学班号|行政班|班号|周次|节次|时间)\\s*[:：]/.test(lines[i]) && !/^(?:[（(]\\s*)?(?:海甸|儋州|城西|桂林洋)?\\s*(?:[男女]\\s*)?\\d{1,2}\\s*(?:班|班级|教学班)[）)]?$/.test(lines[i]) && !nodes(lines[i]) && !timePairs(lines[i]).length) name = true;\n" +
            "    }\n" +
            "    return false;\n" +
            "  }\n" +
            "  function courseText(node) {\n" +
            "    var own = clean(text(node, 0, true));\n" +
            "    if (hasCourseText(own)) return own;\n" +
            "    var nested = node.querySelectorAll('.kbcontent');\n" +
            "    for (var i = 0; i < nested.length; i++) if (hasCourseText(clean(text(nested[i], 0, true)))) return '';\n" +
            "    var full = clean(text(node));\n" +
            "    return hasCourseText(full) ? full : '';\n" +
            "  }\n" +
            "  function courseName(value) {\n" +
            "    var lines=value.split(/\\n+/).map(clean).filter(Boolean);\n" +
            "    for(var i=0;i<lines.length;i++){var m=/^(?:课程名称|课程名|课程)\\s*[:：]\\s*(.+)$/.exec(lines[i]);if(m)return identity(m[1],true);if(weeks(lines[i]).length)break;if(/^(?:(?:海甸|儋州|城西|桂林洋)?\\s*)?(?:[男女]\\s*)?\\d{1,2}\\s*(?:班|班级|教学班)$/.test(lines[i])||/^(?:班级|分组|教学班|教学班号|行政班|班号)\\s*[:：]/.test(lines[i]))continue;if(!/^(?:教师|老师|任课教师|授课教师|教室|地点|周次|节次|时间|学分|学时)\\s*[:：]/.test(lines[i]))return identity(lines[i],true);}return '';\n" +
            "  }\n" +
            "  function chunks(cell, value, strong) {\n" +
            "    var tips=cell.querySelectorAll('li.qz-toolitiplists'),result=[];\n" +
            "    if(tips.length){for(var i=0;i<tips.length;i++){var t=clean(text(tips[i]));if(t)result.push(t);}return result;}\n" +
            "    var selected=cell.querySelectorAll('.kbcontent'),covered=[];\n" +
            "    var own=strong&&clean(text(cell,0,true));if(own&&hasCourseText(own)){result=result.concat(strongChunks(own));covered.push({node:cell,name:courseName(own)});}\n" +
            "    for(var si=0;si<selected.length;si++){\n" +
            "      var specific=courseText(selected[si]);if(!specific)continue;var name=courseName(specific),parent=selected[si].parentNode,skip=false;\n" +
            "      while(parent){for(var ci=0;ci<covered.length;ci++)if(covered[ci].node===parent&&covered[ci].name===name){skip=true;break;}if(skip||parent===cell)break;parent=parent.parentNode;}\n" +
            "      if(!skip){result=result.concat(strongChunks(specific));covered.push({node:selected[si],name:name});}\n" +
            "    }\n" +
            "    return result.length?result:strongChunks(value);\n" +
            "  }\n" +
            "  function weekRanges(matches) {\n" +
            "    var selected=Object.create(null);\n" +
            "    for(var i=0;i<matches.length;i++){\n" +
            "      var token=normalize(matches[i]).replace(/第/g,'').replace(/\\s/g,''),parity=0,m;\n" +
            "      m=/\\((单|双|雙|周|整周)\\)$/.exec(token)||/([单双雙])周?$/.exec(token);\n" +
            "      if(m){parity=(m[1]==='单'?1:(m[1]==='周'||m[1]==='整周'?0:2));token=token.slice(0,m.index);}\n" +
            "      var plain=token.replace(/周/g,'');var range=/^(\\d{1,2})(?:[-~至到](\\d{1,2}))?$/.exec(plain);if(!range)continue;\n" +
            "      var first=+range[1],last=range[2]?+range[2]:first;if(first<1||last<first||last>60)continue;\n" +
            "      if(parity===0&&range[2]){for(var wk=first;wk<=last;wk++)selected[wk]=1;}else for(var week=first;week<=last;week++)if(!parity||week%2===(parity===1?1:0))selected[week]=1;\n" +
            "    }\n" +
            "    var weeks=Object.keys(selected).map(Number).sort(function(x,y){return x-y;}),result=[];\n" +
            "    for(var i=0;i<weeks.length;i++){var from=weeks[i],to=from;while(i+1<weeks.length&&weeks[i+1]===to+1)to=weeks[++i];result.push({from:from,to:to});}\n" +
            "    return result;\n" +
            "  }\n" +
            "  function sectionRanges(value) {\n" +
            "    var v=normalize(value), re=/\\[\\s*([^\\[\\]\\n]*?)\\s*(?:小节|节)\\s*\\]/g,m,lists=[];\n" +
            "    while((m=re.exec(v)))lists.push(m[1]);\n" +
            "    if(!lists.length){var lines=v.split(/\\n+/);for(var li=0;li<lines.length;li++){var line=clean(lines[li]),range='(\\\\d{1,3}(?:\\\\s*[-~至到,，、]\\\\s*\\\\d{1,3})*)';m=new RegExp('^节次\\\\s*[:：]\\\\s*(?:第\\\\s*)?'+range+'\\\\s*(?:(?:小节|节))?$').exec(line)||new RegExp('^第\\\\s*'+range+'\\\\s*(?:小节|节)$').exec(line)||new RegExp('^'+range+'\\\\s*(?:小节|节)$').exec(line);if(m){lists.push(m[1]);break;}}}\n" +
            "    if(!lists.length)return null;\n" +
            "    var values=[];\n" +
            "    for(var i=0;i<lists.length;i++)for(var part of lists[i].replace(/\\s/g,'').split(/[,，、]/)){\n" +
            "      var pair=/^(\\d{1,3})(?:[-~至到](\\d{1,3}))?$/.exec(part);if(!pair)return [];\n" +
            "      var from=+pair[1],to=pair[2]?+pair[2]:from;if(from<1||to<from||to>100)return [];\n" +
            "      for(var n=from;n<=to;n++)if(values.indexOf(n)<0)values.push(n);\n" +
            "    }\n" +
            "    values.sort(function(a,b){return a-b;});var ranges=[];\n" +
            "    for(var i=0;i<values.length;i++){var range={from:values[i],to:values[i]};while(i+1<values.length&&values[i+1]===range.to+1)range.to=values[++i];ranges.push(range);}return ranges;\n" +
            "  }\n" +
            "  function parseBlock(value, day, range, rowTimes, strong) {\n" +
            "    var v=normalize(value).replace(/([ \\t]+)(?=(?:课程名称|课程名|课程|教师|老师|任课教师|授课教师|教室|地点|上课地点|地址|上课地址|教学场地|周次)\\s*[:：])/g,'\\n');\n" +
            "    if(!v||/^(?:无课|空|暂无|[-—]+)$/.test(v))return;\n" +
            "    var lines=v.split(/\\n+/).map(clean).filter(Boolean),name='',common={teachers:[],rooms:[]},beforeWeeks=[],schedules=[],active=null,field='';\n" +
            "    function add(list,value){value=clean(value);if(value&&list.indexOf(value)<0)list.push(value);}\n" +
            "    function classOnly(value){var v=normalize(value).replace(/^\\((.*)\\)$/,'$1');return /^(?:\\(?(?:海甸|儋州|城西|桂林洋)\\)?\\s*)?(?:[男女]\\s*)?(?:\\d{1,3}\\s*(?:班|班级|教学班)|[男女]班|模块\\s*\\d{1,3})$/.test(v)||/^(?:班级|分组|教学班|教学班号|行政班|上课班级|班号)\\s*[:：]/.test(v);}\n" +
            "    function roomLike(value){var v=clean(value);return /^(?:Room|R|教室|地点|上课地点|地址)\\s*[:：]?\\s*[A-Za-z0-9一二三四五六七八九十]+$/i.test(v)||/^(?:\\(?(?:海甸|儋州|城西|桂林洋)\\)?\\s*)?\\d{1,2}[-楼]\\d{2,4}[A-Z]?$/i.test(v)||/^(?:\\(?(?:海甸|儋州|城西|桂林洋)\\)?\\s*)?(?:第一|第二|第三)?运动场[A-Z]?$/i.test(v)||/^(?:海甸)?网络教学\\S*/.test(v)||/^[\u4e00-\u9fffA-Za-z ]{2,30}(?:校区|楼|馆)\\s*\\S+$/.test(v);}\n" +
            "    function displayTeacher(value){return clean(value).replace(/(?:[，,、；;\\s]+|[（(])(?:(?:[（(](?:海甸|儋州|城西|桂林洋)[）)]\\s*)|(?:(?:海甸|儋州|城西|桂林洋)\\s*))?(?:[男女]\\s*)?\\d{1,2}\\s*(?:班|班级|教学班)[）)]?$/,'').trim();}\n" +
            "    for(var i=0;i<lines.length;i++){\n" +
            "      var line=lines[i],m,week=weeks(line);\n" +
            "      if((m=/^(?:课程名称|课程名|课程)\\s*[:：]\\s*(.+)$/.exec(line))){name=clean(m[1]);field='';continue;}\n" +
            "      if((m=/^(?:班级|教学班|教学班号|行政班|上课班级|班号|分组)\\s*[:：]\\s*(.*)$/.exec(line))){if(/^分组/.test(line)&&roomLike(m[1]))add((active||common).rooms,m[1]);field='class';continue;}\n" +
            "      if(classOnly(line)){field='';continue;}\n" +
            "      if((m=/^(?:教师|老师|任课教师|授课教师)\\s*[:：]\\s*(.*)$/.exec(line))){if(!classOnly(m[1])&&!roomLike(m[1]))add((active||common).teachers,displayTeacher(m[1]));field='teacher';continue;}\n" +
            "      if((m=/^(?:教室|地点|上课地点|地址|上课地址|教学场地)\\s*[:：]\\s*(.*)$/.exec(line))){add((active||common).rooms,m[1]);field='room';continue;}\n" +
            "      if(week.length){active={week:week.join(','),section:sectionRanges(line),time:times(line),teachers:[],rooms:[],unmarked:[]};schedules.push(active);field='';continue;}\n" +
            "      if(/^(?:学分|学时|总学时|课程学分|课程性质|课程属性|课程类别|通知单编号|网课群号)\\s*[:：]/.test(line)){field='';continue;}\n" +
            "      var sections=sectionRanges(line),time=times(line);\n" +
            "      if(sections){if(active){active.section=sections;if(time)active.time=time;}field='';continue;}\n" +
            "      if(time){if(active)active.time=time;field='';continue;}\n" +
            "      if(/^(?:周次|节次|时间|星期)\\s*[:：]?\\s*$/.test(line)||clock(line))continue;\n" +
            "      if(field==='teacher'){if(roomLike(line))add((active||common).rooms,line);else add((active||common).teachers,displayTeacher(line));continue;}\n" +
            "      if(field==='room'){add((active||common).rooms,line);continue;}\n" +
            "      if(field==='class')continue;\n" +
            "      add(active?active.unmarked:beforeWeeks,line);\n" +
            "    }\n" +
            "    if(!name&&beforeWeeks.length)name=beforeWeeks.shift();\n" +
            "    function candidates(lines){return lines.filter(function(x){var k=identity(x,true),n=identity(name,true);return k!==n&&!(k.indexOf('...')===k.length-3&&k.length>3&&n.indexOf(k.slice(0,-3))===0);});}\n" +
            "    var before=candidates(beforeWeeks),roomCandidates=before.filter(roomLike),teacherCandidates=before.filter(function(x){return !roomLike(x);});\n" +
            "    if(!common.rooms.length&&roomCandidates.length===1)add(common.rooms,roomCandidates[0]);\n" +
            "    if(!common.teachers.length&&teacherCandidates.length===1)add(common.teachers,displayTeacher(teacherCandidates[0]));\n" +
            "    if(!name||name.length>200){warn('存在无法识别名称的课程块，请核对原课表');return;}\n" +
            "    if(!schedules.length){warn('课程“'+name+'”缺少明确周次，未提取');return;}\n" +
            "    for(var si=0;si<schedules.length;si++){\n" +
            "      var schedule=schedules[si],sections=schedule.section||(schedules.length===1?sectionRanges(v):null)||[range],weekSegments=weekRanges(schedule.week.split(/\\s*,\\s*(?=(?:第\\s*)?\\d)/));\n" +
            "      var remainder=candidates(schedule.unmarked),rooms=remainder.filter(roomLike);\n" +
            "      if(!schedule.rooms.length&&rooms.length===1)add(schedule.rooms,rooms[0]);\n" +
            "      var scheduleRoom=(schedule.rooms.length?schedule.rooms:common.rooms).join(' ');\n" +
            "      if(!scheduleRoom&&remainder.length===1&&!/^(?:Teacher|Instructor)\\b/i.test(remainder[0]))scheduleRoom=remainder[0];\n" +
            "      var teacherText=(schedule.teachers.length?schedule.teachers:common.teachers).join('、');\n" +
            "      if(!teacherText)warn('课程“'+name+'”教师待核对');\n" +
            "      if(!weekSegments.length){warn('课程“'+name+'”周次超出范围或无法识别，未提取');continue;}\n" +
            "      for(var wi=0;wi<weekSegments.length;wi++)for(var ni=0;ni<sections.length;ni++){\n" +
            "        var section=sections[ni],segment=weekSegments[wi];if(!section||section.to<section.from){warn('课程“'+name+'”缺少明确节次，未提取');continue;}\n" +
            "        var weekText=segment.from===segment.to?segment.from+'周':segment.from+'-'+segment.to+'周';\n" +
            "        var course={name:name,teacher:teacherText.slice(0,200),room:scheduleRoom.slice(0,300),day:day,startNode:section.from,step:section.to-section.from+1,startWeek:segment.from,endWeek:segment.to,type:0,weekText:weekText};\n" +
            "        var exact=schedule.time||(schedules.length===1&&sections.length===1?times(v):null);if(exact){course.start=exact.start;course.end=exact.end;}\n" +
            "        var key=JSON.stringify([identity(name,false),identity(teacherText,true),identity(scheduleRoom,true),day,section.from,section.to,weekText,course.start||'',course.end||'']);\n" +
            "        if(!seen[key]){if(courses.length>=500)throw new Error('识别课程超过500条总预算');seen[key]=true;courses.push(course);}\n" +
            "      }\n" +
            "    }\n" +
            "  }\n" +
            "  function parseListTable(table) {\n" +
            "    var rows=table.rows,headers=null,header=-1;\n" +
            "    function column(value){var key=normalize(value).replace(/[\\s:：()（）]/g,'').toLowerCase();\n" +
            "      if(/^(课程名称|课程名|科目|coursename|course|name)$/.test(key))return 'name';\n" +
            "      if(/^(教师|老师|任课教师|授课教师|teacher|instructor)$/.test(key))return 'teacher';\n" +
            "      if(/^(教室|上课地点|教学地点|地点|地址|room|classroom|location)$/.test(key))return 'room';\n" +
            "      if(/^(星期|上课星期|星期几|周几|day|weekday|dayofweek)$/.test(key))return 'day';\n" +
            "      if(/^(周次|上课周次|教学周|weeks|week)$/.test(key))return 'weeks';\n" +
            "      if(/^(节次|上课节次|小节|上课时间|时间|period|periods|nodes|sections)$/.test(key))return 'section';\n" +
            "      return '';}\n" +
            "    for(var ri=0;ri<Math.min(rows.length,20);ri++){var cols=Object.create(null);for(var ci=0;ci<rows[ri].cells.length;ci++){var kind=column(clean(text(rows[ri].cells[ci])));if(kind)cols[kind]=ci;}if(cols.name!==undefined&&cols.day!==undefined&&cols.weeks!==undefined&&cols.section!==undefined){headers=cols;header=ri;break;}}\n" +
            "    if(!headers)return false;recognizedCount++;\n" +
            "    for(var ri=header+1;ri<rows.length;ri++){\n" +
            "      var cells=rows[ri].cells;\n" +
            "      function value(key){var index=headers[key];return index===undefined||!cells[index]?'':clean(text(cells[index]));}\n" +
            "      var name=value('name'),dayText=normalize(value('day')),day=weekday(dayText);if(!day){var match=/^(?:星期|周)?\\s*([一二三四五六日天1-7])$/.exec(dayText);if(match)day=/^[1-7]$/.test(match[1])?+match[1]:(match[1]==='天'?7:'一二三四五六日'.indexOf(match[1])+1);}\n" +
            "      if(!name||!day)continue;var section=value('section'),week=value('weeks');if(!week)continue;\n" +
            "      var content='课程：'+name+'\\n教师：'+value('teacher')+'\\n周次：'+week+'\\n节次：'+section+'\\n教室：'+value('room');\n" +
            "      parseBlock(content,day,nodes(section),times(section),false);\n" +
            "    }\n" +
            "    return true;\n" +
            "  }\n" +
            "  function tableHeader(table) {\n" +
            "    var rows=table.rows;\n" +
            "    for(var ri=0;ri<Math.min(rows.length,20);ri++){var result=Object.create(null),unique=[],col=0;\n" +
            "      for(var ci=0;ci<rows[ri].cells.length;ci++){var cell=rows[ri].cells[ci],day=weekday(clean(text(cell)));if(day&&Math.max(1,+cell.colSpan||1)===1){result[col]=day;if(unique.indexOf(day)<0)unique.push(day);}col+=Math.max(1,+cell.colSpan||1);}\n" +
            "      if(unique.length>=3&&Object.keys(result).length===unique.length)return {days:result,width:col};\n" +
            "    }return null;\n" +
            "  }\n" +
            "  function sharedHeader(table,width) {\n" +
            "    var parent=table.parentNode;\n" +
            "    for(var level=0;parent&&level<4;level++,parent=parent.parentNode){if(!parent.querySelectorAll)continue;var siblings=parent.querySelectorAll('table'),found=null,ambiguous=false;\n" +
            "      for(var i=0;i<siblings.length;i++){if(siblings[i]===table)continue;var header=tableHeader(siblings[i]);if(header&&header.width===width){if(found&&JSON.stringify(found)!==JSON.stringify(header.days))ambiguous=true;found=header.days;}}\n" +
            "      if(found&&!ambiguous)return found;\n" +
            "    }return null;\n" +
            "  }\n" +
            "  function parseTable(table) {\n" +
            "    var rows = table.rows, grid = [], cache = [];\n" +
            "    if (rows.length > 500) { warn('已跳过超过500行的表格'); return; }\n" +
            "    for (var r = 0; r < rows.length; r++) {\n" +
            "      grid[r] = grid[r] || [];\n" +
            "      var cells = rows[r].cells, col = 0;\n" +
            "      for (var ci = 0; ci < cells.length; ci++) {\n" +
            "        if (++cellCount > 20000) throw new Error('表格单元格超过总预算');\n" +
            "        while (grid[r][col]) col++;\n" +
            "        var cell = cells[ci], rs = Math.max(1, +cell.rowSpan || 1), cs = Math.max(1, +cell.colSpan || 1);\n" +
            "        if (col + cs > 64 || rs > 500 || r + rs > rows.length) throw new Error('表格跨行跨列超出范围');\n" +
            "        var origin = {cell:cell,row:r,col:col,rs:rs,cs:cs,value:clean(text(cell))};\n" +
            "        cache.push(origin);\n" +
            "        for (var y = r; y < r + rs; y++) { grid[y] = grid[y] || []; for (var x = col; x < col + cs; x++) { if (grid[y][x]) throw new Error('表格跨行跨列重叠'); grid[y][x] = origin; } }\n" +
            "        col += cs;\n" +
            "      }\n" +
            "    }\n" +
            "    var header = -1, days = Object.create(null);\n" +
            "    for (var hr = 0; hr < grid.length; hr++) {\n" +
            "      var candidate = Object.create(null), unique = [];\n" +
            "      for (var hc = 0; hc < grid[hr].length; hc++) {\n" +
            "        var item = grid[hr][hc], d = item ? weekday(item.value) : 0;\n" +
            "        if (d && item.cs === 1) { candidate[hc] = d; if (unique.indexOf(d) < 0) unique.push(d); }\n" +
            "      }\n" +
            "      if (unique.length >= 3 && Object.keys(candidate).length === unique.length) { header = hr; days = candidate; break; }\n" +
            "    }\n" +
            "    if (header < 0) {\n" +
            "      var width=0;for(var gi=0;gi<grid.length;gi++)width=Math.max(width,grid[gi].length);var borrowed=sharedHeader(table,width);\n" +
            "      if(borrowed){days=borrowed;header=-1;}else{\n" +
            "        var marked=table.querySelectorAll('[name=kbDataTd]');if(marked.length){var first=marked[0].parentNode,row=first&&first.children,dayStart=0;while(row&&dayStart<row.length&&row[dayStart].getAttribute('name')!=='kbDataTd')dayStart++;if(row){for(var dc=dayStart;dc<Math.min(row.length,dayStart+7);dc++)days[dc]=dc-dayStart+1;}header=-1;}\n" +
            "        else{parseListTable(table);return;}\n" +
            "      }\n" +
            "    }\n" +
            "    recognizedCount++;\n" +
            "    function rowInfo(index) {\n" +
            "      var info = null, t = null, rowHasTimes = false;\n" +
            "      for(var ti=0;ti<grid[index].length;ti++){var candidate=grid[index][ti];if(candidate&&!weeks(candidate.value).length&&times(candidate.value)){rowHasTimes=true;break;}}\n" +
            "      for (var x = 0; x < grid[index].length; x++) {\n" +
            "        if (days[x]) continue;\n" +
            "        var o = grid[index][x];\n" +
            "        if (!o || o.value.length > 1000 || weeks(o.value).length) continue;\n" +
            "        var next = nodes(o.value,rowHasTimes);\n" +
            "        if (next && info && (info.from !== next.from || info.to !== next.to)) return {nodes:null,time:null};\n" +
            "        info = info || next; t = t || times(o.value);\n" +
            "      }\n" +
            "      return {nodes:info,time:t};\n" +
            "    }\n" +
            "    for (var row = header + 1; row < grid.length; row++) { var rowTime = rowInfo(row); saveTime(rowTime.nodes, rowTime.time); }\n" +
            "    for (var oi = 0; oi < cache.length; oi++) {\n" +
            "      var originCell = cache[oi];\n" +
            "      if (originCell.row <= header || !days[originCell.col] || !originCell.value) continue;\n" +
            "      if (originCell.cs !== 1) { warn('部分课程横跨多个星期列，未提取'); continue; }\n" +
            "      var begin = rowInfo(originCell.row), finish = rowInfo(originCell.row + originCell.rs - 1);\n" +
            "      var range = begin.nodes && finish.nodes ? {from:begin.nodes.from,to:finish.nodes.to} : begin.nodes || finish.nodes;\n" +
            "      var rt = begin.time && finish.time ? {start:begin.time.start,end:finish.time.end} : null;\n" +
            "      var strong = /^(table1|kbtable|timetable)$/.test(table.id) || originCell.cell.getAttribute('name')==='kbDataTd' || !!originCell.cell.querySelector('.kbcontent') || !!originCell.cell.querySelector('li.qz-toolitiplists');\n" +
            "      var blocks = chunks(originCell.cell, originCell.value, strong);\n" +
            "      for (var bi = 0; bi < blocks.length; bi++) parseBlock(blocks[bi], days[originCell.col], range, rt, strong);\n" +
            "    }\n" +
            "  }\n" +
            "  function scan(doc, depth) {\n" +
            "    if (documents.indexOf(doc) >= 0) return;\n" +
            "    if (depth > 8 || documents.length >= 32) throw new Error('同源框架层级或数量超过总预算');\n" +
            "    documents.push(doc);\n" +
            "    var tables = doc.querySelectorAll('table');\n" +
            "    tableCount += tables.length;\n" +
            "    if (tableCount > 50) throw new Error('页面表格超过50个总预算');\n" +
            "    for (var ti = 0; ti < tables.length; ti++) { scanTimes(tables[ti]); tablesToParse.push(tables[ti]); }\n" +
            "    var frames = doc.querySelectorAll('iframe,frame');\n" +
            "    frameCount += frames.length;\n" +
            "    if (frameCount > 32) throw new Error('页面框架超过32个总预算');\n" +
            "    for (var fi = 0; fi < frames.length; fi++) {\n" +
            "      var child;\n" +
            "      try { child = frames[fi].contentDocument; if (!child && frames[fi].contentWindow) child = frames[fi].contentWindow.document; }\n" +
            "      catch (error) { warn('部分框架跨源，浏览器禁止读取，未提取其中课表'); continue; }\n" +
            "      if (!child || !child.documentElement) { warn('部分框架尚未加载，未提取其中课表'); continue; }\n" +
            "      scan(child, depth + 1);\n" +
            "    }\n" +
            "  }\n" +
            "  try {\n" +
            "    scan(document, 0);\n" +
            "    for (var ti = 0; ti < tablesToParse.length; ti++) parseTable(tablesToParse[ti]);\n" +
            "    for (var ci = 0; ci < courses.length; ci++) {\n" +
            "      var course = courses[ci], range = {from:course.startNode,to:course.startNode+course.step-1};\n" +
            "      var exact = !course.start && exactRange(range);\n" +
            "      if (exact) { course.start = exact.start; course.end = exact.end; }\n" +
            "      if (!course.start) warn('课程“' + course.name + '”缺少第' + range.from + '-' + range.to + '节的准确上课时间，请补充学校作息');\n" +
            "    }\n" +
            "    for (var si = 0; si < schoolTimes.length; si++) {\n" +
            "      var t = schoolTimes[si];\n" +
            "      if (!t.conflict && t.from === t.to) timeList.push({node:t.from,start:t.start,end:t.end});\n" +
            "    }\n" +
            "    timeList.sort(function (a,b) { return a.node-b.node; });\n" +
            "  }\n" +
            "  catch (error) { courses = []; timeList = []; warn(error.message || '课表识别失败'); }\n" +
            "  if (!courses.length) warn(recognizedCount ? '未识别到有明确星期、节次和周次的课表课程' : '当前页面及可读取框架内未找到含星期列的课表');\n" +
            "  var output = JSON.stringify({courses:courses,timeList:timeList,requireExactTimes:true,warnings:warnings});\n" +
            "  if (bytes(output) > 2097152) output = JSON.stringify({courses:[],warnings:['识别结果超过2MB总预算']});\n" +
            "  return output;\n" +
            "})()\n";
    }
}
