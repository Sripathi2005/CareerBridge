package com.careerbridge.testutil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Executes MySQL SQL scripts including files containing DELIMITER blocks
 * (stored procedures and triggers) against a real MySQL Connection.
 */
public final class MysqlScriptExecutor {

    private MysqlScriptExecutor() {
    }

    public static void executeScript(Connection connection, Path scriptPath) throws IOException, SQLException {
        String content = Files.readString(scriptPath, StandardCharsets.UTF_8);
        List<String> statements = parseStatements(content);
        try (Statement stmt = connection.createStatement()) {
            for (String sql : statements) {
                if (!sql.isBlank()) {
                    stmt.execute(sql);
                }
            }
        }
    }

    static List<String> parseStatements(String script) {
        List<String> statements = new ArrayList<>();
        String delimiter = ";";
        StringBuilder current = new StringBuilder();

        String[] lines = script.split("\\R");
        for (String rawLine : lines) {
            String trimmed = rawLine.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                continue;
            }
            if (trimmed.toUpperCase().startsWith("DELIMITER ")) {
                delimiter = trimmed.substring("DELIMITER ".length()).trim();
                continue;
            }

            String lineNoComment = stripTrailingLineComment(rawLine);
            if (lineNoComment.trim().isEmpty()) {
                continue;
            }
            current.append(lineNoComment).append('\n');
            String curTrimmed = current.toString().trim();
            if (curTrimmed.endsWith(delimiter)) {
                String sql = curTrimmed.substring(0, curTrimmed.length() - delimiter.length()).trim();
                if (!sql.isEmpty()) {
                    statements.add(sql);
                }
                current.setLength(0);
            }
        }

        String leftover = current.toString().trim();
        if (!leftover.isEmpty()) {
            statements.add(leftover);
        }
        return statements;
    }

    private static String stripTrailingLineComment(String line) {
        boolean inSingle = false;
        boolean inDouble = false;
        for (int i = 0; i < line.length() - 1; i++) {
            char c = line.charAt(i);
            char prev = i > 0 ? line.charAt(i - 1) : '\0';
            if (c == '\'' && !inDouble && prev != '\\') {
                inSingle = !inSingle;
            } else if (c == '"' && !inSingle && prev != '\\') {
                inDouble = !inDouble;
            } else if (!inSingle && !inDouble && c == '-' && line.charAt(i + 1) == '-'
                    && (i + 2 == line.length() || Character.isWhitespace(line.charAt(i + 2)))) {
                return line.substring(0, i);
            }
        }
        return line;
    }
}
