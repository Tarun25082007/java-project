package com.codejudge.judge;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JudgeProperties {

    @Value("${judge.compile-timeout-seconds:5}")
    private int compileTimeoutSeconds = 5;

    @Value("${judge.run-timeout-seconds:2}")
    private int runTimeoutSeconds = 2;

    @Value("${judge.max-run-timeout-seconds:15}")
    private int maxRunTimeoutSeconds = 15;

    @Value("${judge.max-output-bytes:262144}")
    private int maxOutputBytes = 262_144;

    @Value("${judge.max-concurrent-jobs:4}")
    private int maxConcurrentJobs = 4;

    @Value("${judge.java-max-memory-mb:128}")
    private int javaMaxMemoryMb = 128;

    @Value("${judge.max-memory-mb:512}")
    private int maxMemoryMb = 512;

    @Value("${judge.max-submission-wall-seconds:30}")
    private int maxSubmissionWallSeconds = 30;

    @Value("${judge.fail-fast-on-tle:true}")
    private boolean failFastOnTle = true;

    @Value("${judge.max-source-code-bytes:65536}")
    private int maxSourceCodeBytes = 65_536;

    @Value("${judge.max-queued-jobs:64}")
    private int maxQueuedJobs = 64;

    @Value("${judge.sandbox.mode:process}")
    private String sandboxMode = "process";

    @Value("${judge.docker.image:codejudge-sandbox:latest}")
    private String dockerImage = "codejudge-sandbox:latest";

    public JudgeProperties() {
    }

    public int getCompileTimeoutSeconds() {
        return compileTimeoutSeconds;
    }

    public int getRunTimeoutSeconds() {
        return runTimeoutSeconds;
    }

    public int getMaxRunTimeoutSeconds() {
        return maxRunTimeoutSeconds;
    }

    public int getMaxOutputBytes() {
        return maxOutputBytes;
    }

    public int getMaxConcurrentJobs() {
        return maxConcurrentJobs;
    }

    public int getJavaMaxMemoryMb() {
        return javaMaxMemoryMb;
    }

    public int getMaxMemoryMb() {
        return maxMemoryMb;
    }

    public int getMaxSubmissionWallSeconds() {
        return maxSubmissionWallSeconds;
    }

    public boolean isFailFastOnTle() {
        return failFastOnTle;
    }

    public int getMaxSourceCodeBytes() {
        return maxSourceCodeBytes;
    }

    public int getMaxQueuedJobs() {
        return maxQueuedJobs;
    }

    public String getSandboxMode() {
        return sandboxMode;
    }

    public String getDockerImage() {
        return dockerImage;
    }
}
