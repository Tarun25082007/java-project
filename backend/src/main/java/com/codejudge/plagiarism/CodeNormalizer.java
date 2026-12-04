package com.codejudge.plagiarism;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CodeNormalizer {

    public record PositionedToken(String token, int line) {
    }

    private static final Set<String> KEYWORDS = Set.of(
            // Java
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
            "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
            "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
            "interface", "long", "native", "new", "package", "private", "protected", "public",
            "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
            "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false", "null",
            // C
            "auto", "extern", "register", "signed", "sizeof", "struct", "typedef", "union", "unsigned",
            // Python
            "and", "as", "async", "await", "def", "del", "elif", "except", "from", "global", "in",
            "is", "lambda", "nonlocal", "not", "or", "pass", "raise", "with", "yield", "None", "True", "False"
    );

    private static final String STRING_LITERAL_PATTERN =
            "\"\"\"[\\s\\S]*?\"\"\"|'''[\\s\\S]*?'''|\"(?:\\\\.|[^\"\\\\])*+\"|'(?:\\\\.|[^'\\\\])*+'";
    private static final Pattern C_STYLE_STRIP =
            Pattern.compile(STRING_LITERAL_PATTERN + "|(//[^\\r\\n]*|/\\*[\\s\\S]*?\\*/)");
    private static final Pattern PYTHON_STRIP =
            Pattern.compile(STRING_LITERAL_PATTERN + "|(#[^\\r\\n]*)");
    private static final Pattern TOKEN_PATTERN = Pattern.compile(
            STRING_LITERAL_PATTERN
                    + "|\\b\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?[lLfFdD]?\\b"
                    + "|[A-Za-z_][A-Za-z0-9_]*"
                    + "|==|!=|<=|>=|&&|\\|\\||\\+\\+|--|->|::|<<|>>|\\+=|-=|\\*=|/=|%="
                    + "|[+\\-*/%<>=!&|^~?:;,.(){}\\[\\]]"
    );

    private CodeNormalizer() {
    }

    public static List<String> tokenize(String language, String sourceCode) {
        return tokenizeWithLines(language, sourceCode).stream()
                .map(PositionedToken::token)
                .toList();
    }

    public static List<PositionedToken> tokenizeWithLines(String language, String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) {
            return List.of();
        }
        String lang = language == null ? "" : language.trim().toUpperCase(Locale.ROOT);
        Pattern stripPattern = "PYTHON".equals(lang) ? PYTHON_STRIP : C_STYLE_STRIP;
        String withoutComments = stripCommentsPreservingLines(sourceCode, stripPattern);

        List<PositionedToken> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(withoutComments);
        int cursor = 0;
        int currentLine = 1;

        while (matcher.find()) {
            int start = matcher.start();
            for (int i = cursor; i < start; i++) {
                if (withoutComments.charAt(i) == '\n') {
                    currentLine++;
                }
            }
            cursor = start;

            String raw = matcher.group();
            String normalized;
            if (raw.startsWith("\"") || raw.startsWith("'")) {
                normalized = "STR";
            } else if (Character.isDigit(raw.charAt(0))) {
                normalized = "NUM";
            } else if (Character.isLetter(raw.charAt(0)) || raw.charAt(0) == '_') {
                normalized = KEYWORDS.contains(raw) ? raw : "ID";
            } else {
                normalized = raw;
            }
            tokens.add(new PositionedToken(normalized, currentLine));
        }
        return tokens;
    }

    private static String stripCommentsPreservingLines(String source, Pattern stripPattern) {
        Matcher m = stripPattern.matcher(source);
        StringBuilder sb = new StringBuilder(source.length());
        int last = 0;
        while (m.find()) {
            sb.append(source, last, m.start());
            String comment = m.group(1);
            if (comment == null) {
                sb.append(source, m.start(), m.end());
            } else {
                for (int i = 0; i < comment.length(); i++) {
                    sb.append(comment.charAt(i) == '\n' ? '\n' : ' ');
                }
            }
            last = m.end();
        }
        sb.append(source, last, source.length());
        return sb.toString();
    }
}
