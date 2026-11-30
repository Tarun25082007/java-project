package com.codejudge.judge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JavaRunner implements LanguageRunner {

    private static final Pattern PACKAGE_DECLARATION =
            Pattern.compile("(?m)^\\s*package\\s+[\\w.]+\\s*;\\s*\\R?");
    private static final Pattern COMMENTS_AND_STRINGS =
            Pattern.compile("//[^\\r\\n]*|/\\*[\\s\\S]*?\\*/|\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])+'");
    private static final Pattern PUBLIC_CLASS_NAME =
            Pattern.compile("\\bpublic\\s+(?:(?:abstract|final|sealed|non-sealed)\\s+)*class\\s+([A-Za-z_$][A-Za-z0-9_$]*)");
    private static final Pattern ANY_CLASS_NAME =
            Pattern.compile("\\bclass\\s+([A-Za-z_$][A-Za-z0-9_$]*)");
    private static final Pattern MAIN_METHOD =
            Pattern.compile("\\bvoid\\s+main\\s*\\(");

    private final int javaMaxMemoryMb;
    private String mainClassName = "Main";

    public JavaRunner() {
        this(new JudgeProperties());
    }

    public JavaRunner(JudgeProperties properties) {
        this(properties.getJavaMaxMemoryMb());
    }

    public JavaRunner(int javaMaxMemoryMb) {
        this.javaMaxMemoryMb = javaMaxMemoryMb;
    }

    @Override
    public String languageId() {
        return "JAVA";
    }

    @Override
    public void writeSource(Path workDir, String sourceCode) throws IOException {
        String cleaned = PACKAGE_DECLARATION.matcher(sourceCode).replaceFirst("");
        String codeWithoutCommentsOrStrings = COMMENTS_AND_STRINGS.matcher(cleaned).replaceAll(" ");
        Matcher classMatcher = PUBLIC_CLASS_NAME.matcher(codeWithoutCommentsOrStrings);
        if (classMatcher.find()) {
            this.mainClassName = classMatcher.group(1);
        } else if (MAIN_METHOD.matcher(codeWithoutCommentsOrStrings).find()) {
            Matcher anyClassMatcher = ANY_CLASS_NAME.matcher(codeWithoutCommentsOrStrings);
            this.mainClassName = anyClassMatcher.find() ? anyClassMatcher.group(1) : "Main";
        } else {
            this.mainClassName = "Main";
        }
        Files.writeString(workDir.resolve(mainClassName + ".java"), cleaned, StandardCharsets.UTF_8);
    }

    @Override
    public Optional<List<String>> compileCommand() {
        return Optional.of(List.of("javac", "-J-XX:TieredStopAtLevel=1", mainClassName + ".java"));
    }

    @Override
    public String compilerMissingMessage() {
        return "Java compiler not found on server";
    }

    @Override
    public ProcessBuilder buildRunProcess(Path workDir) {
        return new ProcessBuilder(
                "java",
                "-Xmx" + javaMaxMemoryMb + "m",
                "-Xms32m",
                "-XX:ActiveProcessorCount=1",
                "-XX:TieredStopAtLevel=1",
                "-cp",
                workDir.toString(),
                mainClassName
        ).directory(workDir.toFile());
    }
}
