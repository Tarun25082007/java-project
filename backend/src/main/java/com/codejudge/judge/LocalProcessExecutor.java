package com.codejudge.judge;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LocalProcessExecutor implements SandboxExecutor {

    private static final Set<String> ALLOWED_ENV_KEYS = Set.of(
            "PATH", "Path",
            "SystemRoot", "SYSTEMROOT",
            "WINDIR", "windir",
            "COMSPEC", "ComSpec",
            "PATHEXT",
            "TEMP", "TMP",
            "LANG", "LC_ALL", "LC_CTYPE",
            "HOME"
    );

    @Override
    public ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb) {
        ProcessBuilder pb = new ProcessBuilder(command).directory(workDir.toFile());
        Map<String, String> env = pb.environment();
        Map<String, String> preserved = new java.util.HashMap<>();
        for (String key : ALLOWED_ENV_KEYS) {
            String value = env.get(key);
            if (value != null) {
                preserved.put(key, value);
            }
        }
        env.clear();
        env.putAll(preserved);
        return pb;
    }
}
