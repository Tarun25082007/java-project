package com.codejudge.judge;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class DockerSandboxExecutor implements SandboxExecutor {

    private final String image;

    public DockerSandboxExecutor(String image) {
        this.image = image;
    }

    @Override
    public ProcessBuilder buildProcess(Path workDir, List<String> command, int memoryLimitMb) {
        int safeMemoryMb = Math.max(64, memoryLimitMb);
        List<String> dockerCmd = new ArrayList<>();
        dockerCmd.add("docker");
        dockerCmd.add("run");
        dockerCmd.add("--rm");
        dockerCmd.add("-i");
        dockerCmd.add("--network=none");
        dockerCmd.add("--read-only");
        dockerCmd.add("--tmpfs");
        dockerCmd.add("/tmp:rw,noexec,size=64m");
        dockerCmd.add("--pids-limit=64");
        dockerCmd.add("--memory=" + safeMemoryMb + "m");
        dockerCmd.add("--memory-swap=" + safeMemoryMb + "m");
        dockerCmd.add("--cpus=1");
        dockerCmd.add("--cap-drop=ALL");
        dockerCmd.add("--user=65534:65534");
        dockerCmd.add("-v");
        dockerCmd.add(workDir.toAbsolutePath() + ":/workspace:rw");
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
}
