package com.codejudge.plagiarism;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CodeNormalizer {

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

    private static final Pattern C_STYLE_COMMENTS =
            Pattern.compile("//[^\\r\\n]*|/\\*[\\s\\S]*?\\*/");
    private static final Pattern PYTHON_COMMENTS =
            Pattern.compile("#[^\\r\\n]*");
    private static final Pattern TOKEN_PATTERN = Pattern.compile(
            "\"\"\"[\\s\\S]*?\"\"\"|'''[\\s\\S]*?'''|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'"
                    + "|\\b\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?[lLfFdD]?\\b"
                    + "|[A-Za-z_][A-Za-z0-9_]*"
                    + "|==|!=|<=|>=|&&|\\|\\||\\+\\+|--|->|::|<<|>>|\\+=|-=|\\*=|/=|%="
                    + "|[+\\-*/%<>=!&|^~?:;,.(){}\\[\\]]"
    );

    private CodeNormalizer() {
    }

    public static List<String> tokenize(String language, String sourceCode) {
        if (sourceCode == null || sourceCode.isBlank()) {
            return List.of();
        }
        String lang = language == null ? "" : language.trim().toUpperCase(Locale.ROOT);
        String withoutComments = "PYTHON".equals(lang)
                ? PYTHON_COMMENTS.matcher(sourceCode).replaceAll(" ")
                : C_STYLE_COMMENTS.matcher(sourceCode).replaceAll(" ");

        List<String> tokens = new ArrayList<>();
        Matcher matcher = TOKEN_PATTERN.matcher(withoutComments);
        while (matcher.find()) {
            String raw = matcher.group();
            if (raw.startsWith("\"") || raw.startsWith("'")) {
                tokens.add("STR");
            } else if (Character.isDigit(raw.charAt(0))) {
                tokens.add("NUM");
            } else if (Character.isLetter(raw.charAt(0)) || raw.charAt(0) == '_') {
                tokens.add(KEYWORDS.contains(raw) ? raw : "ID");
            } else {
                tokens.add(raw);
            }
        }
        return tokens;
    }
}
