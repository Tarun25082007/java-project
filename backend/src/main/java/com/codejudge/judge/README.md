# CodeJudge Sandbox Execution Engine (`com.codejudge.judge`)

## Architecture Overview

```
Submission
  └─> CodeSecurityScanner   (pre-compile static guard for Java, C, Python + harnessCode)
        └─> LanguageRunner  (sealed strategy: JavaRunner, CRunner, PythonRunner with optional harness driver)
              └─> SandboxExecutor       (LocalProcessExecutor with sanitized env, or DockerSandboxExecutor)
                    └─> Virtual Threads + Semaphore(4/64)  (bounded concurrent execution & queue cap)
                          └─> OutputComparator             (newline/whitespace normalization & 200-char diff preview)
                                └─> TempDirJanitor         (startup, @Scheduled 5m sweep, and shutdown cleanup)
```

## Diagnostic & Telemetry Endpoints (`JudgeHealthController`)

| Method | Path | Access | Purpose |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/judge/metrics` | `INSTRUCTOR` | Live snapshot of active/queued jobs, verdicts, and avg execution time (consumed by `InstructorDashboard`) |
| `POST` | `/api/judge/dry-run` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | Run ad-hoc `{ language, sourceCode, input, expectedOutput }` JSON |
| `GET` | `/api/judge/demo-presets` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | List built-in Sum of Two Numbers demo presets |
| `POST` | `/api/judge/demo-presets/{name}` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | Execute a named demo preset (`java_accepted`, `java_tle`, etc.) |

## Configuration (`JudgeProperties`)

| Property | Default | Description |
| :--- | :--- | :--- |
| `judge.compile-timeout-seconds` | `5` | Maximum seconds allowed for compilation |
| `judge.run-timeout-seconds` | `2` | Default seconds allowed per test case execution |
| `judge.max-run-timeout-seconds` | `15` | Upper ceiling (seconds) for per-problem `timeLimitMs` |
| `judge.max-output-bytes` | `262144` | Combined stdout + stderr byte limit per test case (256 KB) |
| `judge.max-concurrent-jobs` | `4` | Maximum concurrent sandbox jobs (`Semaphore`) |
| `judge.max-queued-jobs` | `64` | Maximum queued jobs before `RejectedExecutionException` (`503`) |
| `judge.java-max-memory-mb` | `128` | Default heap limit (`-Xmx`) for Java child processes |
| `judge.max-memory-mb` | `512` | Upper ceiling (MB) for per-problem `memoryLimitMb` |
| `judge.max-source-code-bytes` | `65536` | Maximum UTF-8 source code payload size (64 KB) |
| `judge.max-submission-wall-seconds` | `30` | Maximum total wall-clock seconds per submission |
| `judge.fail-fast-on-tle` | `true` | Abort remaining test cases on first `TIME_LIMIT_EXCEEDED` |
| `judge.sandbox.mode` | `process` (`docker` in `prod`) | `LocalProcessExecutor` vs `DockerSandboxExecutor` |
| `judge.docker.image` | `codejudge-sandbox:latest` | Docker image for isolated execution (`sandbox/Dockerfile`) |

> **Containerized `docker` Mode Note:** The root `Dockerfile` sets `-Djava.io.tmpdir=/tmp/codejudge-work`, and `docker-compose.yml` bind-mounts `/tmp/codejudge-work:/tmp/codejudge-work` plus `/var/run/docker.sock:/var/run/docker.sock` (`group_add: ["${DOCKER_GID:-999}"]`) so sibling sandbox containers created by `DockerSandboxExecutor` can read the compiled workspace directory on the host.

## Metrics (`JudgeMetrics.MetricsSnapshot`)

- `activeJobs` — currently executing sandbox jobs
- `queuedJobs` — jobs waiting for a semaphore permit
- `totalSubmissionsProcessed` — total completed evaluations
- `acceptedCount` / `wrongAnswerCount` / `compileErrorCount` / `runtimeErrorCount` / `tleCount` — verdict counters
- `securityBlockedCount` — submissions blocked by `CodeSecurityScanner`
- `averageExecutionTimeMs` — mean execution time across processed submissions
