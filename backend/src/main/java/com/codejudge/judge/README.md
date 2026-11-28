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
