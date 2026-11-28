package com.codejudge.judge;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class CodeSecurityScanner {

    public static final String SECURITY_VIOLATION_MESSAGE =
            "Security violation: restricted API usage detected";

    private static final List<Pattern> JAVA_BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bRuntime\\s*\\.\\s*getRuntime\\b"),
            Pattern.compile("\\bProcessBuilder\\b"),
            Pattern.compile("\\bjava\\s*\\.\\s*nio\\s*\\.\\s*file\\s*\\.\\s*Files\\b"),
            Pattern.compile("\\bSystem\\s*\\.\\s*exit\\b"),
            Pattern.compile("\\bjava\\s*\\.\\s*net\\s*\\."),
            Pattern.compile("\\bClass\\s*\\.\\s*forName\\b")
    );

    private static final List<Pattern> C_BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bsystem\\s*\\("),
            Pattern.compile("\\bfork\\s*\\("),
            Pattern.compile("\\bexec\\w*\\s*\\("),
            Pattern.compile("\\bpopen\\s*\\(")
    );

    private static final List<Pattern> PYTHON_BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bos\\s*\\.\\s*system\\b"),
            Pattern.compile("\\bsubprocess\\b"),
            Pattern.compile("\\beval\\s*\\("),
            Pattern.compile("\\bexec\\s*\\("),
            Pattern.compile("\\b__import__\\b")
    );

    private CodeSecurityScanner() {
    }

    /**
     * Scans source code for restricted APIs before compilation or execution.
     *
     * @return an error message if a blocked pattern is found, or empty if safe.
     */
    public static Optional<String> scan(String language, String sourceCode) {
        if (language == null || sourceCode == null) {
            return Optional.empty();
        }
        String normalized = language.trim().toUpperCase(Locale.ROOT);
        List<Pattern> patterns = switch (normalized) {
            case "JAVA" -> JAVA_BLOCKED_PATTERNS;
            case "C" -> C_BLOCKED_PATTERNS;
            case "PYTHON" -> PYTHON_BLOCKED_PATTERNS;
            default -> List.of();
        };

        for (Pattern pattern : patterns) {
            if (pattern.matcher(sourceCode).find()) {
                return Optional.of(SECURITY_VIOLATION_MESSAGE);
            }
        }
        return Optional.empty();
    }
}
