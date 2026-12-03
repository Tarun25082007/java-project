package com.codejudge.judge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class CRunner implements LanguageRunner {

    private final String binaryName;

    public CRunner() {
        this(!System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT)
                .contains("win"));
    }

    public CRunner(boolean linuxTarget) {
        this.binaryName = linuxTarget ? "main" : "main.exe";
    }

    @Override
    public String languageId() {
        return "C";
    }

    @Override
    public void writeSource(Path workDir, String sourceCode) throws IOException {
        Files.writeString(workDir.resolve("main.c"), sourceCode, StandardCharsets.UTF_8);
    }

    @Override
    public void writeSource(Path workDir, String sourceCode, String harnessCode) throws IOException {
        if (harnessCode == null || harnessCode.isBlank()) {
            writeSource(workDir, sourceCode);
            return;
        }
        Files.writeString(workDir.resolve("solution.c"), sourceCode, StandardCharsets.UTF_8);
        Files.writeString(workDir.resolve("main.c"), harnessCode, StandardCharsets.UTF_8);
    }

    @Override
    public Optional<List<String>> compileCommand() {
        return compileCommand(false);
    }

    @Override
    public Optional<List<String>> compileCommand(boolean hasHarness) {
        if (hasHarness) {
            return Optional.of(List.of("gcc", "main.c", "solution.c", "-o", binaryName));
        }
        return Optional.of(List.of("gcc", "main.c", "-o", binaryName));
    }

    @Override
    public String compilerMissingMessage() {
        return "GCC compiler not found on server";
    }

    @Override
    public ProcessBuilder buildRunProcess(Path workDir) {
        return new ProcessBuilder(workDir.resolve(binaryName).toString())
                .directory(workDir.toFile());
    }
}
