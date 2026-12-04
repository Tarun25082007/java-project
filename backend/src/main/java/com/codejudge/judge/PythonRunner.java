package com.codejudge.judge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class PythonRunner implements LanguageRunner {

    private final String pythonExecutable;

    public PythonRunner() {
        this(!System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT)
                .contains("win"));
    }

    public PythonRunner(boolean linuxTarget) {
        this.pythonExecutable = linuxTarget ? "python3" : "python";
    }

    @Override
    public String languageId() {
        return "PYTHON";
    }

    @Override
    public void writeSource(Path workDir, String sourceCode) throws IOException {
        Files.writeString(workDir.resolve("main.py"), sourceCode, StandardCharsets.UTF_8);
    }

    @Override
    public void writeSource(Path workDir, String sourceCode, String harnessCode) throws IOException {
        if (harnessCode == null || harnessCode.isBlank()) {
            writeSource(workDir, sourceCode);
            return;
        }
        Files.writeString(workDir.resolve("solution.py"), sourceCode, StandardCharsets.UTF_8);
        String prefix = "import sys as __cj_sys\n__cj_sys.path.insert(0, \".\")\n";
        String runnerCode = harnessCode.contains("solution")
                ? prefix + "del __cj_sys\n" + harnessCode
                : prefix + "from solution import *\ndel __cj_sys\n" + harnessCode;
        Files.writeString(workDir.resolve("main.py"), runnerCode, StandardCharsets.UTF_8);
    }

    @Override
    public Optional<List<String>> compileCommand() {
        return Optional.empty();
    }

    @Override
    public String compilerMissingMessage() {
        return "Python interpreter not found on server";
    }

    @Override
    public ProcessBuilder buildRunProcess(Path workDir) {
        return new ProcessBuilder(pythonExecutable, "-I", "-u", "main.py")
                .directory(workDir.toFile());
    }
}
