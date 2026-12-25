package com.dayu.xueyetixing;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class CourseImportParserTest {
    private static int checks;
    private static final Config CONFIG = new Config();

    public static void main(String[] args) throws Exception {
        CourseImportParser.Result own = parse("{\"semester\":\"2026-9-2\",\"courses\":[{\"name\":\"数学\",\"day\":\"MONDAY\",\"slot\":0,\"from\":1,\"to\":16,\"custom\":{\"start\":\"08:05\",\"end\":\"09:40\"}}]}");
        eq(own.courses.size(), 1); eq(own.semester, LocalDate.of(2026, 9, 2));
        eq(own.courses.get(0).getCustom().getStart(), LocalTime.of(8, 5));
        eq(own.courses.get(0).getDay(), DayOfWeek.MONDAY); eq(own.warnings.size(), 0);
        fails("unmodifiable courses", new Check() { public void run() throws Exception { own.courses.clear(); } });
        fails("unmodifiable warnings", new Check() { public void run() throws Exception { own.warnings.add("x"); } });

        CourseImportParser.Result odd = parse("[" + standard("数学", "1", "1", "2", "1", "16", "1") + "]");
        eq(odd.courses.size(), 8); eq(odd.courses.get(7).getFromWeek(), 15); eq(odd.courses.get(7).getToWeek(), 15);
        yes(!odd.warnings.isEmpty());
        CourseImportParser.Result even = parse("[" + standard("数学", "7", "3", "2", "1", "16", "2") + "]");
        eq(even.courses.size(), 8); eq(even.courses.get(0).getFromWeek(), 2); eq(even.courses.get(7).getToWeek(), 16);
        eq(even.courses.get(0).getSlot(), 1);
        eq(parse("[" + standard("体育", "3", "1", "2", "2", "2", "1") + "]").courses.size(), 1);
        CourseImportParser.Result sparse = parse("[{\"name\":\"英语\",\"day\":\"周日\",\"slot\":4,\"weekText\":\"1-3周,5周,7-10周(双)\"}]");
        eq(sparse.courses.size(), 4); eq(sparse.courses.get(0).getFromWeek(), 1); eq(sparse.courses.get(0).getToWeek(), 3);
        eq(sparse.courses.get(1).getFromWeek(), 5); eq(sparse.courses.get(2).getFromWeek(), 8); eq(sparse.courses.get(3).getFromWeek(), 10);
        CourseImportParser.Result weekArray = parse("[{\"name\":\"英语\",\"day\":\"Fri\",\"slot\":0,\"weeks\":[1,2,4,6]}]");
        eq(weekArray.courses.size(), 3); eq(weekArray.courses.get(0).getToWeek(), 2);
        eq(parse("[{\"name\":\"英语\",\"day\":\"7\",\"slot\":0,\"weekText\":\"1,3,5周(单)\"}]").courses.size(), 3);

        String times = "[{\"node\":1,\"startTime\":\"08:10\",\"endTime\":\"08:55\"},{\"node\":2,\"startTime\":\"09:05\",\"endTime\":\"09:50\"}]";
        CourseImportParser.Result exact = parse("{\"timeList\":" + times + ",\"courses\":[" + standard("物理", "2", "1", "2", "1", "8", "0") + "]}");
        eq(exact.courses.get(0).getCustom().getStart(), LocalTime.of(8, 10));
        eq(exact.courses.get(0).getCustom().getEnd(), LocalTime.of(9, 50)); eq(exact.warnings.size(), 0);
        String wakeup = "{\"id\":1,\"name\":\"默认\"}\n" + times + "\n{\"id\":1,\"tableName\":\"学期\",\"startDate\":\"2026-9-2\"}\n[{\"id\":7,\"courseName\":\"高等数学\"}]\n[{\"id\":7,\"day\":1,\"startNode\":1,\"step\":2,\"startWeek\":1,\"endWeek\":4,\"type\":1,\"ownTime\":false,\"startTime\":\"00:00\",\"endTime\":\"00:00\",\"teacher\":\"A\",\"room\":\"101\"}]";
        CourseImportParser.Result wake = parse(wakeup);
        eq(wake.courses.size(), 2); eq(wake.courses.get(0).getName(), "高等数学");
        eq(wake.courses.get(0).getTeacher(), "A"); eq(wake.courses.get(0).getCustom().getEnd(), LocalTime.of(9, 50));
        eq(wake.semester, LocalDate.of(2026, 9, 2));
        CourseImportParser.Result ownWake = parse(wakeup.replace("\"ownTime\":false", "\"ownTime\":true").replace("\"startTime\":\"00:00\",\"endTime\":\"00:00\"", "\"startTime\":\"12:05\",\"endTime\":\"12:55\""));
        eq(ownWake.courses.get(0).getCustom().getStart(), LocalTime.of(12, 5));

        String csv = "课程名称,星期,节次,周次,教师,教室\r\n\"数学,进阶\",周一,1-2,\"1-3周,5周\",\"A\"\"B\",\"教学楼\n101\"\r\n";
        CourseImportParser.Result c = parse(csv);
        eq(c.courses.size(), 2); eq(c.courses.get(0).getName(), "数学,进阶");
        eq(c.courses.get(0).getTeacher(), "A\"B"); eq(c.courses.get(0).getRoom(), "教学楼 101");
        eq(parse("courseName,day,startNode,step,startWeek,endWeek,type,start,end\nEnglish,Tuesday,2,1,1,2,all,08:30,09:00").courses.get(0).getCustom().getStart(), LocalTime.of(8, 30));
        CourseImportParser.Result approx = parse("[" + standard("实验", "1", "2", "3", "1", "8", "0") + "]");
        eq(approx.courses.get(0).getCustom().getStart(), LocalTime.of(8, 0)); eq(approx.courses.get(0).getCustom().getEnd(), LocalTime.of(11, 25));
        yes(approx.warnings.get(0).contains("近似"));
        CourseImportParser.Result web = parse("{\"courses\":[{\"name\":\"课程\",\"teacher\":\"教师\",\"room\":\"地点\",\"day\":4,\"startNode\":5,\"step\":2,\"startWeek\":1,\"endWeek\":9,\"type\":0,\"weekText\":\"1-3周,5-9周(单)\",\"start\":\"14:00\",\"end\":\"15:30\"}],\"warnings\":[\"校对\"]}");
        eq(web.courses.size(), 4); eq(web.warnings.get(0), "校对");

        String base = "{\"name\":\"数学\",\"day\":1,\"slot\":0,\"from\":1,\"to\":3}";
        eq(parse("[" + base + "," + base + "]").courses.size(), 1);
        CourseImportParser.Result overlap = parse("[" + base + "," + base.replace("\"from\":1,\"to\":3", "\"from\":2,\"to\":5") + "]");
        eq(overlap.courses.size(), 1); eq(overlap.courses.get(0).getToWeek(), 5);
        String differences = "[" + base + "," + base.replace("\"slot\":0", "\"slot\":1") + "," + base.replace("\"day\":1", "\"day\":2") + "," + base.replace("\"name\":\"数学\"", "\"name\":\"物理\"") + "," + base.replace("\"name\":\"数学\"", "\"name\":\"数学\",\"teacher\":\"A\"") + "," + base.replace("\"name\":\"数学\"", "\"name\":\"数学\",\"room\":\"101\"") + "]";
        eq(parse(differences).courses.size(), 4);
        String sameTime = base.replace("\"slot\":0", "\"slot\":4,\"custom\":{\"start\":\"08:00\",\"end\":\"09:35\"}");
        eq(parse("[" + base + "," + sameTime + "]").courses.size(), 1);
        eq(parse("[" + base + "," + sameTime.replace("08:00", "08:01") + "]").courses.size(), 2);
        eq(parse("[" + base.replace("数学", "\\u6570\\u5b66") + "]").courses.get(0).getName(), "数学");

        String[] bad = {
            "", "{}", "[]", "{\"courses\":[]}", "[{\"name\":\"A\"}]", "{\"courseList\":true}",
            base + " trailing", "[" + base.replace("\"day\":1", "\"day\":0") + "]",
            "[" + base.replace("\"slot\":0", "\"slot\":5") + "]",
            "[" + base.replace("\"from\":1", "\"from\":0") + "]",
            "[" + base.replace("\"to\":3", "\"to\":61") + "]",
            "[" + base.replace("\"from\":1", "\"from\":4") + "]",
            "[" + base.replace("\"slot\":0", "\"slot\":1.2") + "]",
            "[" + base.replace("\"day\":1", "\"day\":true") + "]",
            "{\"name\":\"A\",\"name\":\"B\"}", "[" + standard("A", "1", "11", "2", "1", "4", "0") + "]",
            "{\"semester\":\"2026-2-30\",\"courses\":[" + base + "]}",
            "[{\"name\":\"A\",\"day\":1,\"slot\":0,\"weekText\":\"上半学期\"}]",
            "[{\"name\":\"A\",\"day\":1,\"slot\":0,\"from\":1,\"to\":4,\"type\":3}]",
            "[{\"name\":\"A\",\"day\":1,\"slot\":0,\"weekText\":\"1-16周(双)\",\"type\":1}]",
            "[{\"name\":\"A\",\"day\":1,\"slot\":0,\"from\":1,\"to\":4,\"custom\":{\"start\":\"08:00\",\"end\":\"07:00\"}}]",
            "[{\"name\":\"A\",\"day\":1,\"start\":\"08:00\",\"from\":1,\"to\":4}]",
            "课程名称,星期,节次,周次\nA,周一,1-2,\"1-16周", "课程名称,星期,节次,周次\nA,周一,1-2,1-16周,extra",
            "课程名称,星期,节次,周次\n\"A\"x,周一,1-2,1-16周", "课程名称,星期,周次\nA,周一,1-16周",
            "[{\"name\":\"A\",\"day\":1,\"startNode\":1,\"startWeek\":1,\"endWeek\":4}]",
            "{\"timeList\":[{\"node\":1,\"start\":\"08:00\",\"end\":\"08:45\"}],\"courses\":[" + standard("A", "1", "1", "2", "1", "4", "0") + "]}",
            wakeup.replace("\"id\":7,\"day\"", "\"id\":8,\"day\"")
        };
        for (final String input : bad) fails("invalid input", new Check() { public void run() throws Exception { parse(input); } });
        final String tooLarge = repeat("中", 700000);
        fails("byte limit", new Check() { public void run() throws Exception { parse(tooLarge); } });
        StringBuilder many = new StringBuilder("[");
        for (int i = 0; i < 501; i++) { if (i > 0) many.append(','); many.append(base); }
        final String tooMany = many.append(']').toString();
        fails("record limit", new Check() { public void run() throws Exception { parse(tooMany); } });
        StringBuilder expanded = new StringBuilder("[");
        for (int i = 0; i < 20; i++) { if (i > 0) expanded.append(','); expanded.append(standard("课程" + i, "1", "1", "2", "1", "60", "1")); }
        final String tooExpanded = expanded.append(']').toString();
        fails("expanded limit", new Check() { public void run() throws Exception { parse(tooExpanded); } });
        yes(CourseImportParser.extractionScript().contains("JSON.stringify"));
        yes(!CourseImportParser.extractionScript().contains("document.cookie"));
        yes(!CourseImportParser.extractionScript().contains("fetch("));
        String source = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("CourseImportExtraction.js")), java.nio.charset.StandardCharsets.UTF_8).replace("\r\n", "\n");
        eq(CourseImportParser.extractionScript(), source);
        CourseImportParser.Result qz = parse("{\"courses\":[{\"name\":\"合成课程\",\"teacher\":\"合成教师\",\"room\":\"(海甸)4-208\",\"day\":1,\"startNode\":3,\"step\":2,\"weekText\":\"4-5,7-10,12-18(周)\",\"start\":\"09:45\",\"end\":\"11:25\"}]}");
        eq(qz.courses.size(), 3); eq(qz.courses.get(0).getFromWeek(), 4); eq(qz.courses.get(0).getToWeek(), 5);
        eq(qz.courses.get(1).getFromWeek(), 7); eq(qz.courses.get(1).getToWeek(), 10);
        eq(qz.courses.get(2).getFromWeek(), 12); eq(qz.courses.get(2).getToWeek(), 18);
        eq(qz.courses.get(0).getTeacher(), "合成教师"); eq(qz.courses.get(0).getRoom(), "(海甸)4-208");
        eq(qz.courses.get(0).getCustom().getStart(), LocalTime.of(9, 45)); eq(qz.warnings.size(), 0);
        eq(qz.courses.get(0).getSlot(), 1); eq(qz.courses.get(0).getCustom().getEnd(), LocalTime.of(11, 25));
        CourseImportParser.Result qzOdd = parse("[{\"name\":\"合成课程\",\"day\":1,\"slot\":1,\"weekText\":\"1-9(单周)\"}]");
        eq(qzOdd.courses.size(), 5); eq(qzOdd.courses.get(4).getFromWeek(), 9);
        CourseImportParser.Result qzEven = parse("[{\"name\":\"合成课程\",\"day\":1,\"slot\":1,\"weekText\":\"2-10(双周)\"}]");
        eq(qzEven.courses.size(), 5); eq(qzEven.courses.get(4).getFromWeek(), 10);
        failsWith("{\"courses\":[],\"warnings\":[\"部分框架跨源，浏览器禁止读取，未提取其中课表\"]}", "部分框架跨源");
        failsWith("{\"courses\":[],\"warnings\":[\"表格文本超过2MB总预算\"]}", "2MB总预算");
        failsWith("{\"courses\":[],\"warnings\":[\"a\",\"b\",\"c\",\"d\",\"e\",\"f\",\"最终失败原因\"]}", "最终失败原因");
        String late = "{\"requireExactTimes\":true,\"semester\":\"2026-9-2\",\"marker\":{\"keep\":true,\"decimal\":1.25,\"text\":\"a\\n\\\"b\\\\c\"},\"courses\":["
                + standard("晚课甲", "1", "11", "2", "1", "16", "0") + ","
                + standard("深夜课", "2", "13", "2", "1", "16", "0") + ","
                + standard("晚课乙", "3", "11", "2", "1", "16", "0") + "]}";
        CourseImportParser.MissingTimesException missing = missing(late);
        eq(missing.source, late); eq(missing.missing.size(), 3);
        eq(missing.missing.get(0).courseName, "晚课甲"); eq(missing.missing.get(0).name, "晚课甲");
        eq(missing.missing.get(0).key, "11-12"); eq(missing.missing.get(1).startNode, 13);
        eq(missing.missing.get(1).endNode, 14); eq(missing.missing.get(2).rowIndex, 2);
        yes(missing.getMessage().contains("晚课甲") && missing.getMessage().contains("第11-12节") && missing.getMessage().contains("第13-14节"));
        yes(!missing.getMessage().contains("timeList") && !missing.getMessage().contains("start/end"));
        final CourseImportParser.MissingTimesException immutableMissing = missing;
        fails("unmodifiable missing", new Check() { public void run() { immutableMissing.missing.clear(); } });
        java.util.Map<String, Hours> supplied = new java.util.LinkedHashMap<String, Hours>();
        supplied.put("11-12", new Hours(LocalTime.of(19, 10), LocalTime.of(20, 45)));
        String partial = CourseImportParser.supplyTimes(late, supplied);
        CourseImportParser.MissingTimesException left = missing(partial);
        eq(left.missing.size(), 1); eq(left.missing.get(0).rowIndex, 1); eq(left.missing.get(0).key, "13-14");
        yes(partial.contains("\"keep\":true") && partial.contains("\"decimal\":1.25") && partial.contains("a\\u000a\\\"b\\\\c"));
        String completed = CourseImportParser.applyCourseTime(partial, 1, new Hours(LocalTime.of(21, 0), LocalTime.of(22, 35)));
        CourseImportParser.Result lateResult = parse(completed);
        eq(lateResult.courses.size(), 3); eq(lateResult.semester, LocalDate.of(2026, 9, 2));
        eq(lateResult.courses.get(0).getCustom().getStart(), LocalTime.of(19, 10));
        eq(lateResult.courses.get(1).getCustom().getEnd(), LocalTime.of(22, 35));
        eq(lateResult.courses.get(2).getCustom().getEnd(), LocalTime.of(20, 45)); eq(lateResult.warnings.size(), 0);
        eq(lateResult.courses.get(1).getSlot(), 4);
        String lateNodes = "{\"requireExactTimes\":true,\"timeList\":[{\"node\":11,\"start\":\"19:10\",\"end\":\"19:55\"},{\"node\":12,\"start\":\"20:00\",\"end\":\"20:45\"}],\"courses\":[" + standard("晚课甲", "1", "11", "2", "1", "16", "0") + "]}";
        CourseImportParser.Result actualNodes = parse(lateNodes);
        eq(actualNodes.courses.get(0).getCustom().getStart(), LocalTime.of(19, 10)); eq(actualNodes.courses.get(0).getCustom().getEnd(), LocalTime.of(20, 45));
        CourseImportParser.MissingTimesException incomplete = missing(lateNodes.replace(",{\"node\":12,\"start\":\"20:00\",\"end\":\"20:45\"}", ""));
        eq(incomplete.missing.get(0).key, "11-12");
        failsWith(lateNodes.replace("20:00", "19:50"), "交叠或倒序");
        eq(missing("{\"requireExactTimes\":true,\"courses\":[" + standard("学校早课", "1", "1", "2", "1", "4", "0") + "]}").missing.get(0).key, "1-2");
        StringBuilder twentyFive = new StringBuilder("{\"requireExactTimes\":true,\"courses\":[");
        for (int i = 0; i < 24; i++) {
            if (i > 0) twentyFive.append(',');
            twentyFive.append(standard("课程" + i, "1", "1", "2", "1", "4", "0").replace("\"type\":0", "\"type\":0,\"start\":\"08:00\",\"end\":\"09:35\""));
        }
        twentyFive.append(',').append(standard("第25条课程", "5", "11", "2", "1", "4", "0")).append("]}");
        CourseImportParser.MissingTimesException twentyFifth = missing(twentyFive.toString());
        eq(twentyFifth.missing.size(), 1); eq(twentyFifth.missing.get(0).rowIndex, 24); eq(twentyFifth.missing.get(0).key, "11-12");
        CourseImportParser.Result all25 = parse(CourseImportParser.applyCourseTime(twentyFifth.source, 24, new Hours(LocalTime.of(19, 10), LocalTime.of(20, 45))));
        eq(all25.courses.size(), 25); eq(all25.courses.get(24).getName(), "第25条课程");
        String nested = "{\"semester\":\"2026-9-2\",\"data\":{\"courses\":[" + standard("深夜课", "2", "13", "2", "1", "16", "0") + "]}}";
        eq(parse(CourseImportParser.applyCourseTime(nested, 0, new Hours(LocalTime.of(21, 0), LocalTime.of(22, 35)))).courses.get(0).getName(), "深夜课");
        eq(parse(CourseImportParser.applyCourseTime("[" + standard("晚课", "2", "11", "2", "1", "16", "0") + "]", 0, new Hours(LocalTime.of(19, 10), LocalTime.of(20, 45)))).courses.size(), 1);
        final String timeInput = late;
        fails("invalid correction index", new Check() { public void run() throws Exception { CourseImportParser.applyCourseTime(timeInput, 3, new Hours(LocalTime.of(19, 10), LocalTime.of(20, 45))); } });
        fails("invalid correction hours", new Check() { public void run() throws Exception { CourseImportParser.applyCourseTime(timeInput, 0, new Hours(LocalTime.of(20, 45), LocalTime.of(19, 10))); } });
        fails("CSV correction rejected", new Check() { public void run() throws Exception { CourseImportParser.applyCourseTime("name,day\nA,1", 0, new Hours(LocalTime.of(19, 10), LocalTime.of(20, 45))); } });
        List<Course> repeatedWeeks = new ArrayList<Course>();
        repeatedWeeks.add(new Course("w1", "线性代数A1", "梁莉、梁莉", "(海甸)5-314", DayOfWeek.TUESDAY, 0, 1, 1, CONFIG.getPeriods().get(0), false));
        repeatedWeeks.add(new Course("w2", "线性代数A1", "梁莉", "(海甸)5-314", DayOfWeek.TUESDAY, 0, 2, 2, CONFIG.getPeriods().get(0), false));
        eq(CourseDeduplicator.uniqueCourseCount(repeatedWeeks, CONFIG), 1);
        eq(CourseDeduplicator.normalize(repeatedWeeks, CONFIG).size(), 1);
        System.out.println("CourseImportParserTest PASS " + checks + " checks");
    }
    private static CourseImportParser.MissingTimesException missing(String text) throws Exception {
        checks++;
        try { parse(text); }
        catch (CourseImportParser.MissingTimesException expected) { return expected; }
        throw new AssertionError("expected missing school times");
    }
    private static void failsWith(String text, String message) throws Exception {
        checks++;
        try { parse(text); } catch (Exception expected) {
            if (expected.getMessage().contains(message)) return;
            throw new AssertionError("expected error containing " + message + ", got " + expected.getMessage());
        }
        throw new AssertionError("expected parse failure");
    }
    private static CourseImportParser.Result parse(String text) throws Exception { return CourseImportParser.parse(text, CONFIG); }
    private static String standard(String name, String day, String start, String step, String from, String to, String type) {
        return "{\"courseName\":\"" + name + "\",\"day\":" + day + ",\"startNode\":" + start + ",\"step\":" + step + ",\"startWeek\":" + from + ",\"endWeek\":" + to + ",\"type\":" + type + "}";
    }
    private static String repeat(String text, int count) { StringBuilder b = new StringBuilder(); for (int i = 0; i < count; i++) b.append(text); return b.toString(); }
    private static void eq(Object actual, Object expected) { checks++; if (!expected.equals(actual)) throw new AssertionError("expected " + expected + ", got " + actual); }
    private static void yes(boolean value) { checks++; if (!value) throw new AssertionError("condition false"); }
    private interface Check { void run() throws Exception; }
    private static void fails(String label, Check c) throws Exception { checks++; try { c.run(); } catch (Exception expected) { return; } throw new AssertionError("expected failure: " + label); }
}

final class Course {
    private final String id, name, teacher, room;
    private final DayOfWeek day;
    private final int slot, fromWeek, toWeek;
    private final Hours custom;
    private final boolean sample;
    Course(String id, String name, String teacher, String room, DayOfWeek day, int slot, int fromWeek, int toWeek, Hours custom, boolean sample) {
        this.id=id; this.name=name; this.teacher=teacher; this.room=room; this.day=day; this.slot=slot; this.fromWeek=fromWeek; this.toWeek=toWeek; this.custom=custom; this.sample=sample;
    }
    public String getId() { return id; } public String getName() { return name; }
    public String getTeacher() { return teacher; } public String getRoom() { return room; }
    public DayOfWeek getDay() { return day; } public int getSlot() { return slot; }
    public int getFromWeek() { return fromWeek; } public int getToWeek() { return toWeek; }
    public Hours getCustom() { return custom; } public boolean getSample() { return sample; }
}
final class Hours {
    private final LocalTime start, end;
    Hours(LocalTime start, LocalTime end) { this.start=start; this.end=end; }
    public LocalTime getStart() { return start; } public LocalTime getEnd() { return end; }
}
final class Config {
    public LocalDate getSemester() { return LocalDate.of(2026, 9, 1); }
    public List<Hours> getPeriods() {
        String[] values = {"08:00", "09:35", "09:45", "11:25", "14:30", "16:10", "16:35", "18:15", "19:20", "21:00"};
        List<Hours> periods = new ArrayList<Hours>();
        for (int i = 0; i < values.length; i += 2) periods.add(new Hours(LocalTime.parse(values[i]), LocalTime.parse(values[i+1])));
        return periods;
    }
}
