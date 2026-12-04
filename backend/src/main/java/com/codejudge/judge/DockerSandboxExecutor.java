package com.codejudge.judge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class DockerSandboxExecutor implements SandboxExecutor {

    private final String image;

    public DockerSandboxExecutor(String image) {
        this.image = image;
    }

    @Override
    public ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb) {
        return buildProcess(workDir, command, memoryLimitMb, null);
    }

    @Override
    public ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb, String executionId) {
        return buildProcess(workDir, command, memoryLimitMb, executionId, false);
    }

    @Override
    public ProcessBuilder buildProcess(
            Path workDir, List<String> command, int memoryLimitMb, String executionId, boolean readOnlyWorkspace) {
        if (readOnlyWorkspace) {
            ensureWorldReadableWorkDir(workDir);
        } else {
            ensureWorldWritableWorkDir(workDir);
        }
        boolean isJvm = command != null && !command.isEmpty()
                && (command.get(0).endsWith("java") || command.get(0).endsWith("javac"));
        int safeMemoryMb = isJvm ? Math.max(128, memoryLimitMb + 128) : Math.max(64, memoryLimitMb);
        List<String> dockerCmd = new ArrayList<>();
        dockerCmd.add("docker");
        dockerCmd.add("run");
        dockerCmd.add("--rm");
        dockerCmd.add("-i");
        if (executionId != null && !executionId.isBlank()) {
            dockerCmd.add("--name");
            dockerCmd.add(containerName(executionId));
        }
        dockerCmd.add("--network=none");
        dockerCmd.add("--read-only");
        dockerCmd.add("--tmpfs");
        dockerCmd.add("/tmp:rw,noexec,size=64m");
        dockerCmd.add("--pids-limit=64");
        dockerCmd.add("--memory=" + safeMemoryMb + "m");
        dockerCmd.add("--memory-swap=" + safeMemoryMb + "m");
        dockerCmd.add("--cpus=1");
        dockerCmd.add("--cap-drop=ALL");
        dockerCmd.add("--security-opt=no-new-privileges");
        dockerCmd.add("--user=65534:65534");
        dockerCmd.add("-v");
        dockerCmd.add(workDir.toAbsolutePath() + (readOnlyWorkspace ? ":/workspace:ro" : ":/workspace:rw"));
        dockerCmd.add("-w");
        dockerCmd.add("/workspace");
        dockerCmd.add(image);
        String hostWorkDir = workDir.toAbsolutePath().toString();
        String normalizedWorkDir = workDir.toString();
        for (String arg : command) {
            if (arg.startsWith(hostWorkDir)) {
                String rel = arg.substring(hostWorkDir.length()).replace('\\', '/');
                dockerCmd.add(rel.isEmpty() ? "/workspace" : "/workspace" + (rel.startsWith("/") ? rel : "/" + rel));
            } else if (arg.startsWith(normalizedWorkDir)) {
                String rel = arg.substring(normalizedWorkDir.length()).replace('\\', '/');
                dockerCmd.add(rel.isEmpty() ? "/workspace" : "/workspace" + (rel.startsWith("/") ? rel : "/" + rel));
            } else {
                dockerCmd.add(arg);
            }
        }
        return new ProcessBuilder(dockerCmd);
    }

    @Override
    public void cleanup(String executionId) {
        if (executionId == null || executionId.isBlank()) {
            return;
        }
        try {
            Process p = new ProcessBuilder("docker", "rm", "-f", containerName(executionId))
                    .redirectErrorStream(true)
                    .start();
            if (!p.waitFor(5, TimeUnit.SECONDS)) {
                p.destroyForcibly();
            }
        } catch (IOException ignored) {
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String containerName(String executionId) {
        return "judge-" + executionId.replaceAll("[^a-zA-Z0-9_.-]", "");
    }

    private void ensureWorldWritableWorkDir(Path workDir) {
        if (workDir == null || !Files.exists(workDir)) {
            return;
        }
        try {
            Files.setPosixFilePermissions(workDir, PosixFilePermissions.fromString("rwxrwxrwx"));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Non-POSIX filesystems (e.g., Windows) do not support POSIX permissions.
        }
    }

    private void ensureWorldReadableWorkDir(Path workDir) {
        if (workDir == null || !Files.exists(workDir)) {
            return;
        }
        try (var stream = Files.list(workDir)) {
            Files.setPosixFilePermissions(workDir, PosixFilePermissions.fromString("rwxr-xr-x"));
            stream.forEach(p -> {
                try {
                    if (Files.isRegularFile(p)) {
                        Files.setPosixFilePermissions(p, PosixFilePermissions.fromString(
                                Files.isExecutable(p) ? "rwxr-xr-x" : "rw-r--r--"));
                    }
                } catch (UnsupportedOperationException | IOException ignored) {
                }
            });
        } catch (UnsupportedOperationException | IOException ignored) {
            // Non-POSIX filesystems (e.g., Windows) do not support POSIX permissions.
        }
    }
}
