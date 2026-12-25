package com.dayu.xueyetixing;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jxl.Sheet;
import jxl.Workbook;
import jxl.WorkbookSettings;
import org.json.JSONArray;
import org.json.JSONObject;

/** Detects the selected file format before passing its contents to the course parser. */
final class CourseImportFile {
    private static final byte[] OLE = {(byte)0xd0, (byte)0xcf, 0x11, (byte)0xe0, (byte)0xa1, (byte)0xb1, 0x1a, (byte)0xe1};
    private static final String DAYS = "一二三四五六日";
    private static final String[] SECTION_TIMES = {"07:40-08:25", "08:35-09:20", "09:45-10:30", "10:40-11:25",
            "14:30-15:15", "15:25-16:10", "16:35-17:20", "17:30-18:15", "19:20-20:05", "20:15-21:00", "21:10-21:55"};
    private static final Pattern CLOCKS = Pattern.compile("(\\d{2}:\\d{2})\\s*[-–—]\\s*(\\d{2}:\\d{2})");
    private static final Pattern ROW_NODES = Pattern.compile("\\((\\d{1,2}(?:\\s*[,、]\\s*\\d{1,2})*)\\)");
    private static final Pattern MEETING = Pattern.compile("([0-9,，、\\-–— ]+)\\s*(?:\\(周\\)|周)\\s*\\[([0-9,，、\\-–— ]+)节\\]");

    private static final Pattern TERM_CODE = Pattern.compile("(?<![0-9])20[0-9]{2}-20[0-9]{2}-[12](?![0-9])");

    private CourseImportFile() {}

    static String read(byte[] bytes) throws Exception {
        if (startsWith(bytes, OLE)) return readWorkbook(bytes, null);
        if (startsWith(bytes, new byte[]{'P','K',3,4})) throw new IOException("请选择教务系统导出的 .xls 原表、WakeUp 文件、JSON 或 CSV");
        if (startsWith(bytes, new byte[]{(byte)0xff,(byte)0xfe})) return new String(bytes, StandardCharsets.UTF_16LE);
        if (startsWith(bytes, new byte[]{(byte)0xfe,(byte)0xff})) return new String(bytes, StandardCharsets.UTF_16BE);
        try { return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString(); }
        catch (CharacterCodingException error) {
            try { return Charset.forName("GB18030").newDecoder().decode(ByteBuffer.wrap(bytes)).toString(); }
            catch (CharacterCodingException invalid) { throw new IOException("文件编码无法识别，请重新导出课表"); }
        }
    }

    private static boolean startsWith(byte[] bytes, byte[] prefix) {
        if (bytes.length < prefix.length) return false;
        for (int i = 0; i < prefix.length; i++) if (bytes[i] != prefix[i]) return false;
        return true;
    }

    static String readHainanExport(byte[] bytes, String term) throws Exception {
        if (!startsWith(bytes, OLE)) throw new IOException("海大没有返回 Excel 课表");
        return readWorkbook(bytes, term);
    }

    private static String readWorkbook(byte[] bytes, String term) throws Exception {
        WorkbookSettings settings = new WorkbookSettings();
        settings.setSuppressWarnings(true);
        Workbook workbook;
        try { workbook = Workbook.getWorkbook(new ByteArrayInputStream(bytes), settings); }
        catch (jxl.read.biff.BiffException | RuntimeException error) { throw new IOException("无法读取这个 .xls 文件，请重新导出课表", error); }
        try {
            for (Sheet sheet : workbook.getSheets()) {
                JSONObject result = readGrid(sheet, term);
                if (result != null) return result.toString();
            }
            throw new IOException("Excel 文件中未找到教务课表的星期列和节次行");
        } finally { workbook.close(); }
    }

    private static JSONObject readGrid(Sheet sheet, String term) throws Exception {
        if (sheet.getRows() > 500 || sheet.getColumns() > 80) return null;
        for (int header = 0; header < Math.min(30, sheet.getRows()); header++) {
            int[] days = new int[sheet.getColumns()];
            int count = 0, labelColumn = -1;
            for (int column = 0; column < days.length; column++) {
                String name = cell(sheet, column, header).replace("星期", "").replace("周", "");
                if (name.length() == 1 && DAYS.indexOf(name) >= 0) {
                    days[column] = DAYS.indexOf(name) + 1;
                    if (++count == 1) labelColumn = column - 1;
                }
            }
            if (count < 5 || labelColumn < 0) continue;
            if (term != null && !hasTerm(sheet, header, term)) continue;
            JSONArray courses = new JSONArray(), warnings = new JSONArray();
            for (int row = header + 1; row < sheet.getRows(); row++) {
                String label = cell(sheet, labelColumn, row);
                Matcher times = CLOCKS.matcher(label), nodes = ROW_NODES.matcher(label);
                if (!nodes.find() || !times.find()) continue;
                String[] rowNodes = nodes.group(1).split("\\s*[,、]\\s*");
                int rowFirst = Integer.parseInt(rowNodes[0]), rowLast = Integer.parseInt(rowNodes[rowNodes.length - 1]);
                for (int column = 0; column < days.length; column++) {
                    if (days[column] == 0) continue;
                    String value = cell(sheet, column, row);
                    if (value.isEmpty()) continue;
                    for (String block : value.split("\\n[ \\t]*\\n+")) {
                        addMeeting(courses, warnings, block, days[column], rowFirst, rowLast, times.group(1), times.group(2));
                        if (courses.length() > 500) throw new IOException("Excel 课表超过500条");
                    }
                }
            }
            if (courses.length() > 0) return new JSONObject().put("courses", courses).put("warnings", warnings).put("requireExactTimes", true);
        }
        return null;
    }

    private static boolean hasTerm(Sheet sheet, int header, String term) {
        for (int row = 0; row < header; row++) {
            for (int column = 0; column < sheet.getColumns(); column++) {
                Matcher terms = TERM_CODE.matcher(cell(sheet, column, row));
                while (terms.find()) if (term.equals(terms.group())) return true;
            }
        }
        return false;
    }

    private static String cell(Sheet sheet, int column, int row) {
        return sheet.getCell(column, row).getContents().replace("\r\n", "\n").replace('\r','\n').trim();
    }

    private static void addMeeting(JSONArray courses, JSONArray warnings, String block, int day,
                                   int rowFirst, int rowLast, String rowStart, String rowEnd) throws Exception {
        List<String> lines = new ArrayList<>();
        for (String line : block.split("\\n")) if (!line.trim().isEmpty()) lines.add(line.trim());
        for (int i = 1; i < lines.size(); i++) {
            Matcher match = MEETING.matcher(lines.get(i));
            if (!match.matches()) continue;
            String teacher = i > 1 ? lines.get(i - 1) : "";
            StringBuilder name = new StringBuilder(lines.get(0));
            for (int j = 1; j < i - 1; j++) name.append(lines.get(j));
            String room = i + 1 < lines.size() ? lines.get(i + 1) : "";
            String[] span = match.group(2).trim().split("\\s*[,，、–—-]\\s*");
            int first = Integer.parseInt(span[0]), last = Integer.parseInt(span[span.length - 1]);
            JSONObject course = new JSONObject().put("name", name.toString()).put("teacher", teacher)
                    .put("room", room).put("day", day).put("startNode", first).put("endNode", last)
                    .put("weekText", match.group(1).trim() + "周");
            if (first == rowFirst && last == rowLast) {
                course.put("start", rowStart).put("end", rowEnd);
            } else if (rowFirst >= 1 && rowLast <= SECTION_TIMES.length && first >= rowFirst && last <= rowLast
                    && SECTION_TIMES[rowFirst - 1].startsWith(rowStart) && SECTION_TIMES[rowLast - 1].endsWith(rowEnd)) {
                course.put("start", SECTION_TIMES[first - 1].substring(0,5)).put("end", SECTION_TIMES[last - 1].substring(6));
            } else if (first >= rowFirst && last <= rowLast) {
                course.put("start", rowStart).put("end", rowEnd);
                String warning = "“" + name + "”第" + first + "–" + last + "节暂用原表合计时段 " + rowStart + "–" + rowEnd + "，请核对具体上下课时间。";
                boolean seen = false;
                for (int j = 0; j < warnings.length(); j++) seen |= warning.equals(warnings.getString(j));
                if (!seen && warnings.length() < 100) warnings.put(warning);
            }
            courses.put(course);
            return;
        }
        if (!lines.isEmpty()) throw new IOException("Excel 表中有课程缺少可识别的周次或节次，请核对原表格式");
    }
}
