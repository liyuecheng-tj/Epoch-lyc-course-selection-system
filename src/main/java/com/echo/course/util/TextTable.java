package com.echo.course.util;
import java.util.ArrayList;
import java.util.List;
//让课程表和课表里的中文字段在终端里对齐；按显示宽度计算每列宽，决定补多少空格
//核心方法：displayWidth
public final class TextTable {
    private static final String GAP = "  ";
    private final boolean withHeader;
    private final String[] headers;
    private final List<String[]> rows = new ArrayList<>();
    public TextTable(String... headers) {
        this(true, headers);
    }

    public TextTable(boolean withHeader, String... headers) {
        this.withHeader = withHeader;
        this.headers = headers.clone();
    }

    public TextTable addRow(Object... cells) {
        if (cells.length != headers.length) {
            throw new IllegalArgumentException(
                    "列数不一致：表头 " + headers.length + " 列，本行 " + cells.length + " 列");
        }
        String[] row = new String[cells.length];
        for (int i = 0; i < cells.length; i++) {
            row[i] = cells[i] == null ? "" : String.valueOf(cells[i]);
        }
        rows.add(row);
        return this;
    }

    public String render() {
        int[] widths = new int[headers.length];
        if (withHeader) {
            for (int i = 0; i < headers.length; i++) {
                widths[i] = displayWidth(headers[i]);
            }
        }
        for (String[] row : rows) {
            for (int i = 0; i < headers.length; i++) {
                widths[i] = Math.max(widths[i], displayWidth(row[i]));
            }
        }
        StringBuilder sb = new StringBuilder();
        if (withHeader) {
            appendLine(sb, headers, widths);
            sb.append("-".repeat(totalWidth(widths))).append('\n');
        }
        for (String[] row : rows) {
            appendLine(sb, row, widths);
        }
        return sb.toString();
    }
    private static void appendLine(StringBuilder sb, String[] cells, int[] widths) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                line.append(GAP);
            }
            line.append(pad(cells[i], widths[i]));
        }
        // 去掉行尾多余空格，避免文件/控制台里出现看不见的空白
        int end = line.length();
        while (end > 0 && line.charAt(end - 1) == ' ') {
            end--;
        }
        sb.append(line, 0, end).append('\n');
    }
    private static int totalWidth(int[] widths) {
        int total = 0;
        for (int width : widths) {
            total += width;
        }
        return total + GAP.length() * (widths.length - 1);
    }
    private static String pad(String text, int width) {
        StringBuilder sb = new StringBuilder(text);
        for (int i = displayWidth(text); i < width; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }

    static int displayWidth(String text) {
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            width += isWide(codePoint) ? 2 : 1;
            i += Character.charCount(codePoint);
        }
        return width;
    }
    private static boolean isWide(int codePoint) {
        return (codePoint >= 0x1100 && codePoint <= 0x115F)      // 韩文字母
                || (codePoint >= 0x2E80 && codePoint <= 0xA4CF)  // 中日韩部首、假名、汉字
                || (codePoint >= 0xAC00 && codePoint <= 0xD7A3)  // 韩文音节
                || (codePoint >= 0xF900 && codePoint <= 0xFAFF)  // 兼容汉字
                || (codePoint >= 0xFE30 && codePoint <= 0xFE6F)  // 兼容形式
                || (codePoint >= 0xFF00 && codePoint <= 0xFF60)  // 全角标点、全角字母
                || (codePoint >= 0xFFE0 && codePoint <= 0xFFE6); // 全角货币等
    }
}