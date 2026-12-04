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
            Pattern.compile("//[^\\r\\n]*|/\\*[\\s\\S]*?\\*/|\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\])*+\"|'(?:\\\\.|[^'\\\\])++'");
    private static final Pattern PUBLIC_CLASS_NAME =
            Pattern.compile("\\bpublic\\s+(?:(?:abstract|final|sealed|non-sealed)\\s+)*class\\s+([A-Za-z_$][A-Za-z0-9_$]*)");
    private static final Pattern ANY_CLASS_NAME =
            Pattern.compile("\\bclass\\s+([A-Za-z_$][A-Za-z0-9_$]*)");
    private static final Pattern MAIN_METHOD =
            Pattern.compile("\\bvoid\\s+main\\s*\\(");

    private final int javaMaxMemoryMb;
    private String mainClassName = "Main";
    private String studentFileName;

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
        this.studentFileName = null;
        String cleaned = PACKAGE_DECLARATION.matcher(sourceCode).replaceFirst("");
        this.mainClassName = detectClassName(cleaned, "Main");
        Files.writeString(workDir.resolve(mainClassName + ".java"), cleaned, StandardCharsets.UTF_8);
    }

    @Override
    public void writeSource(Path workDir, String sourceCode, String harnessCode) throws IOException {
        if (harnessCode == null || harnessCode.isBlank()) {
            writeSource(workDir, sourceCode);
            return;
        }
        String cleanedStudent = PACKAGE_DECLARATION.matcher(sourceCode).replaceFirst("");
        String cleanedHarness = PACKAGE_DECLARATION.matcher(harnessCode).replaceFirst("");
        this.mainClassName = detectClassName(cleanedHarness, "Main");
        String studentClass = detectClassName(cleanedStudent, "Solution");
        if (studentClass.equals(this.mainClassName)) {
            studentClass = "Solution";
        }
        this.studentFileName = studentClass + ".java";
        Files.writeString(workDir.resolve(this.studentFileName), cleanedStudent, StandardCharsets.UTF_8);
        Files.writeString(workDir.resolve(this.mainClassName + ".java"), cleanedHarness, StandardCharsets.UTF_8);
    }

    private String detectClassName(String cleanedSource, String fallback) {
        String codeWithoutCommentsOrStrings = COMMENTS_AND_STRINGS.matcher(cleanedSource).replaceAll(" ");
        Matcher classMatcher = PUBLIC_CLASS_NAME.matcher(codeWithoutCommentsOrStrings);
        if (classMatcher.find()) {
            return classMatcher.group(1);
        }
        if (MAIN_METHOD.matcher(codeWithoutCommentsOrStrings).find()) {
            Matcher anyClassMatcher = ANY_CLASS_NAME.matcher(codeWithoutCommentsOrStrings);
            return anyClassMatcher.find() ? anyClassMatcher.group(1) : fallback;
        }
        Matcher anyClassMatcher = ANY_CLASS_NAME.matcher(codeWithoutCommentsOrStrings);
        return anyClassMatcher.find() ? anyClassMatcher.group(1) : fallback;
    }

    @Override
    public Optional<List<String>> compileCommand() {
        return compileCommand(false);
    }

    @Override
    public Optional<List<String>> compileCommand(boolean hasHarness) {
        if (hasHarness && studentFileName != null) {
            return Optional.of(List.of(
                    "javac", "-J-XX:TieredStopAtLevel=1", mainClassName + ".java", studentFileName));
        }
        return Optional.of(List.of("javac", "-J-XX:TieredStopAtLevel=1", mainClassName + ".java"));
    }

    @Override
    public String compilerMissingMessage() {
        return "Java compiler not found on server";
    }

    @Override
    public ProcessBuilder buildRunProcess(Path workDir) {
        int minHeapMb = Math.min(32, Math.max(8, javaMaxMemoryMb));
        return new ProcessBuilder(
                "java",
                "-Xmx" + javaMaxMemoryMb + "m",
                "-Xms" + minHeapMb + "m",
                "-XX:ActiveProcessorCount=1",
                "-XX:TieredStopAtLevel=1",
                "-cp",
                workDir.toString(),
                mainClassName
        ).directory(workDir.toFile());
    }
}
