package com.codejudge.judge;

import java.nio.file.Path;
import java.util.List;

public interface SandboxExecutor {

    ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb);
}
