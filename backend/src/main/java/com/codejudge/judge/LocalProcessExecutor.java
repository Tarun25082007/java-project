package com.codejudge.judge;

import java.nio.file.Path;
import java.util.List;

public class LocalProcessExecutor implements SandboxExecutor {

    @Override
    public ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb) {
        return new ProcessBuilder(command).directory(workDir.toFile());
    }
}
