package com.codejudge.judge;

import java.nio.file.Path;
import java.util.List;

public interface SandboxExecutor {

    ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb);

    default ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb, String executionId) {
        return buildProcess(workDir, command, memoryLimitMb);
    }

    default void cleanup(String executionId) {
    }
}
