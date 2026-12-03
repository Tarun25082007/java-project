package com.codejudge.judge;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public sealed interface LanguageRunner permits JavaRunner, CRunner, PythonRunner {

    String languageId();

    void writeSource(Path workDir, String sourceCode) throws IOException;

    default void writeSource(Path workDir, String sourceCode, String harnessCode) throws IOException {
        writeSource(workDir, sourceCode);
    }

    Optional<List<String>> compileCommand();

    default Optional<List<String>> compileCommand(boolean hasHarness) {
        return compileCommand();
    }

    String compilerMissingMessage();

    ProcessBuilder buildRunProcess(Path workDir);
}
