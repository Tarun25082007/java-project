package com.codejudge.judge;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public final class CodeSecurityScanner {

    public static final String SECURITY_VIOLATION_MESSAGE =
            "Security violation: restricted API usage detected";

    private static final Pattern JAVA_UNICODE_ESCAPE =
            Pattern.compile("\\\\u+[0-9a-fA-F]{4}");

    private static final List<Pattern> JAVA_BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bRuntime\\s*\\.\\s*getRuntime\\b"),
            Pattern.compile("\\bProcessBuilder\\b"),
            Pattern.compile("\\bjava\\s*\\.\\s*nio\\s*\\.\\s*file\\b"),
            Pattern.compile("\\bFiles\\s*\\."),
            Pattern.compile("\\bjava\\s*\\.\\s*io\\s*\\.\\s*File"),
            Pattern.compile("\\b(?:FileReader|FileWriter|FileInputStream|FileOutputStream|RandomAccessFile)\\b"),
            Pattern.compile("\\bnew\\s+File\\s*\\("),
            Pattern.compile("\\bSystem\\s*\\.\\s*exit\\b"),
            Pattern.compile("\\bSystem\\s*\\.\\s*getenv\\b"),
            Pattern.compile("\\bSystem\\s*\\.\\s*load(?:Library)?\\b"),
            Pattern.compile("\\bjava\\s*\\.\\s*net\\s*\\."),
            Pattern.compile("\\bjava\\s*\\.\\s*lang\\s*\\.\\s*reflect\\b"),
            Pattern.compile("\\bClass\\s*\\.\\s*forName\\b"),
            Pattern.compile("\\bScriptEngineManager\\b"),
            Pattern.compile("\\bnew\\s+Thread\\b"),
            Pattern.compile("\\bExecutors\\s*\\."),
            Pattern.compile("\\bForkJoinPool\\b"),
            Pattern.compile("\\bThread\\s*\\.\\s*(?:ofVirtual|ofPlatform|startVirtualThread)\\b"),
            Pattern.compile("\\bProcessHandle\\b"),
            Pattern.compile("\\bMethodHandles\\b"),
            Pattern.compile("\\bUnsafe\\b"),
            Pattern.compile("\\bURLClassLoader\\b"),
            Pattern.compile("\\bjavax\\s*\\.\\s*script\\b")
    );

    private static final List<Pattern> C_BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bsystem\\s*\\("),
            Pattern.compile("\\bfork\\s*\\("),
            Pattern.compile("\\bexec\\w*\\s*\\("),
            Pattern.compile("\\bpopen\\s*\\("),
            Pattern.compile("\\bfopen\\s*\\("),
            Pattern.compile("\\bremove\\s*\\("),
            Pattern.compile("\\brename\\s*\\("),
            Pattern.compile("\\bsyscall\\s*\\("),
            Pattern.compile("\\b(?:__)?asm(?:__)?\\b"),
            Pattern.compile("sys/socket\\.h"),
            Pattern.compile("dlfcn\\.h"),
            Pattern.compile("##"),
            Pattern.compile("#\\s*include\\s*\""),
            Pattern.compile("#\\s*include\\s*<\\s*[/\\\\.]"),
            Pattern.compile("<\\s*unistd\\.h\\s*>"),
            Pattern.compile("<\\s*fcntl\\.h\\s*>"),
            Pattern.compile("\\b(?:open|unlink|chmod|kill)\\s*\\(")
    );

    private static final List<Pattern> PYTHON_BLOCKED_PATTERNS = List.of(
            Pattern.compile("\\bos\\s*\\.\\s*system\\b"),
            Pattern.compile("\\bos\\s*\\.\\s*popen\\b"),
            Pattern.compile("\\bos\\s*\\.\\s*remove\\b"),
            Pattern.compile("\\bfrom\\s+os\\s+import\\b"),
            Pattern.compile("\\bos\\s*\\."),
            Pattern.compile("\\bsys\\s*\\.\\s*modules\\b"),
            Pattern.compile("\\b(?:globals|locals|vars|breakpoint)\\s*\\("),
            Pattern.compile("__subclasses__"),
            Pattern.compile("__globals__"),
            Pattern.compile("\\bsubprocess\\b"),
            Pattern.compile("\\beval\\s*\\("),
            Pattern.compile("\\bexec\\s*\\("),
            Pattern.compile("\\b__import__\\b"),
            Pattern.compile("\\bopen\\s*\\("),
            Pattern.compile("\\bgetattr\\s*\\("),
            Pattern.compile("\\bimportlib\\b"),
            Pattern.compile("\\b(?:__)?builtins(?:__)?\\b"),
            Pattern.compile("\\bcompile\\s*\\("),
            Pattern.compile("\\bsocket\\b"),
            Pattern.compile("\\burllib\\b"),
            Pattern.compile("\\bshutil\\b"),
            Pattern.compile("\\bpathlib\\b"),
            Pattern.compile("\\bctypes\\b")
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
        if ("JAVA".equals(normalized) && JAVA_UNICODE_ESCAPE.matcher(sourceCode).find()) {
            return Optional.of(SECURITY_VIOLATION_MESSAGE);
        }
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
