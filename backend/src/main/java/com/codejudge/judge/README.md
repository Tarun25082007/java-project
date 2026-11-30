# CodeJudge Sandbox Execution Engine (`com.codejudge.judge`)

## Architecture Overview

```
Submission
  └─> CodeSecurityScanner   (pre-compile static guard for Java, C, Python)
        └─> LanguageRunner  (sealed strategy: JavaRunner, CRunner, PythonRunner)
              └─> ProcessBuilder        (isolated temp dir, -Xmx128m, 2s/5s timeouts)
                    └─> Virtual Threads + Semaphore(4)  (concurrent I/O & CPU cap)
                          └─> OutputComparator          (newline/whitespace normalization & 200-char diff preview)
                                └─> TempDirJanitor      (startup/shutdown cleanup of orphaned judge_* dirs)
```

## Integration Snippet for Person 2 (`SubmissionService`)

```java
@Service
public class SubmissionService {
    private final JudgeExecutionManager judgeExecutionManager;

    public SubmissionService(JudgeExecutionManager judgeExecutionManager) {
        this.judgeExecutionManager = judgeExecutionManager;
    }

    public CompletableFuture<JudgeResult> grade(String language, String sourceCode, List<TestCaseInput> cases) {
        return judgeExecutionManager.submitJob(language, sourceCode, cases);
    }
}
```

## Temporary Test Endpoints (`JudgeHealthController`)

| Method | Path | Purpose |
| :--- | :--- | :--- |
| `POST` | `/api/judge/dry-run` | Run ad-hoc `{ language, sourceCode, input, expectedOutput }` JSON |
| `GET` | `/api/judge/metrics` | Live snapshot of active/queued jobs, verdicts, and avg execution time |
| `GET` | `/api/judge/demo-presets` | List built-in Sum of Two Numbers demo presets |
| `POST` | `/api/judge/demo-presets/{name}` | Execute a named demo preset (`java_accepted`, `java_tle`, etc.) |

> **Note:** `JudgeHealthController` is a standalone diagnostic/demo controller and can be safely removed after full integration with `data/` and `frontend/`.

## Sandbox Pipeline Sequence

```mermaid
sequenceDiagram
    participant S as Submission
    participant JEM as JudgeExecutionManager
    participant SJS as SandboxJudgeService
    participant CSS as CodeSecurityScanner
    participant LR as LanguageRunner
    participant VT as Virtual Threads (stdin/stdout/stderr)
    participant OC as OutputComparator
    participant JM as JudgeMetrics

    S->>JEM: submitJob(language, sourceCode, testCases)
    JEM->>SJS: evaluate(language, sourceCode, testCases)
    SJS->>SJS: Check maxSourceCodeBytes (64 KB)
    SJS->>CSS: scan(language, sourceCode)
    alt Security Violation Found
        CSS-->>SJS: SECURITY_VIOLATION_MESSAGE
        SJS-->>JEM: RUNTIME_ERROR
        JEM->>JM: recordCompletion() -> securityBlockedCount
    else Security Check Passed
        CSS-->>SJS: Empty (Safe)
        SJS->>LR: writeSource() & compileCommand()
        SJS->>LR: buildRunProcess()
        LR->>VT: Spawn Virtual Threads for stdin/stdout/stderr
        VT-->>SJS: Bounded stdout/stderr & exitCode
        SJS->>OC: normalize() / matches() / truncate()
        OC-->>SJS: TestCaseOutcome
        SJS-->>JEM: JudgeResult
        JEM->>JM: recordCompletion() -> verdict counters
    end
    JEM-->>S: CompletableFuture<JudgeResult>
```

## Configuration (`JudgeProperties`)

| Property | Default | Description |
| :--- | :--- | :--- |
| `judge.compile-timeout-seconds` | `5` | Maximum seconds allowed for compilation |
| `judge.run-timeout-seconds` | `2` | Maximum seconds allowed per test case execution |
| `judge.max-output-bytes` | `262144` | Combined stdout + stderr byte limit per test case (256 KB) |
| `judge.max-concurrent-jobs` | `4` | Maximum concurrent sandbox jobs (`Semaphore`) |
| `judge.java-max-memory-mb` | `128` | Heap limit (`-Xmx`) for Java child processes |
| `judge.max-source-code-bytes` | `65536` | Maximum UTF-8 source code payload size (64 KB) |

## Metrics (`JudgeMetrics.MetricsSnapshot`)

- `activeJobs` — currently executing sandbox jobs
- `queuedJobs` — jobs waiting for a semaphore permit
- `totalSubmissionsProcessed` — total completed evaluations
- `acceptedCount` — `ACCEPTED` verdicts
- `wrongAnswerCount` — `WRONG_ANSWER` verdicts
- `compileErrorCount` — `COMPILATION_ERROR` verdicts
- `runtimeErrorCount` — `RUNTIME_ERROR` verdicts (excluding security blocks)
- `tleCount` — `TIME_LIMIT_EXCEEDED` verdicts
- `securityBlockedCount` — submissions blocked by `CodeSecurityScanner`
- `averageExecutionTimeMs` — mean execution time across processed submissions

## Handoff Note (`API_CONTRACT.md`)

- `judge/` supports **`PYTHON`** alongside **`JAVA`** and **`C`**.
- `API_CONTRACT.md` currently lists only `JAVA` and `C`; coordinate with the team before updating the shared contract.
