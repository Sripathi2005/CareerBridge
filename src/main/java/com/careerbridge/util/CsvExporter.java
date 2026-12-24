package com.careerbridge.util;

import java.util.List;

/**
 * Generates RFC 4180 compliant CSV strings with proper escaping.
 */
public final class CsvExporter {

    private CsvExporter() {
    }

    public static String toCsv(String[] headers, List<Object[]> rows) {
        StringBuilder sb = new StringBuilder();
        appendRow(sb, headers);
        for (Object[] row : rows) {
            appendRow(sb, row);
        }
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, Object[] cells) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escape(cells[i]));
        }
        sb.append("\r\n");
    }

    public static String escape(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        boolean needsQuotes = text.contains(",") || text.contains("\"")
                || text.contains("\n") || text.contains("\r");
        if (needsQuotes) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
