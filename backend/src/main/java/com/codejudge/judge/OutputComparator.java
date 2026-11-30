package com.codejudge.judge;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class OutputComparator {

    public static final int MAX_PREVIEW_CHARS = 200;
    public static final int MAX_ERROR_CHARS = 4000;

    private OutputComparator() {
    }

    /**
     * Normalizes line endings (\r\n and \r to \n), trims trailing horizontal whitespace
     * on each line, and removes trailing blank lines.
     */
    public static String normalize(String value) {
        if (value == null) {
            return "";
        }
        String unifiedNewlines = value.replace("\r\n", "\n").replace("\r", "\n");
        String trimmedLines = Arrays.stream(unifiedNewlines.split("\n", -1))
                .map(OutputComparator::trimTrailingHorizontalWhitespace)
                .collect(Collectors.joining("\n"));
        return trimmedLines.replaceAll("\\n+$", "");
    }

    public static boolean matches(String actual, String expected) {
        return normalize(actual).equals(normalize(expected));
    }

    public static String truncatePreview(String value) {
        return truncate(value, MAX_PREVIEW_CHARS);
    }

    public static String truncate(String value, int maxChars) {
        if (value == null || maxChars <= 0) {
            return "";
        }
        if (value.length() <= maxChars) {
            return value;
        }
        if (maxChars <= 3) {
            return value.substring(0, maxChars);
        }
        return value.substring(0, maxChars - 3) + "...";
    }

    private static String trimTrailingHorizontalWhitespace(String line) {
        int end = line.length();
        while (end > 0 && (line.charAt(end - 1) == ' ' || line.charAt(end - 1) == '\t')) {
            end--;
        }
        return end == line.length() ? line : line.substring(0, end);
    }
}
