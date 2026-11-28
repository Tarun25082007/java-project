# Audit Fix Report

## Executive Summary
- **Total issues found:** 5
- **Fixed:** 5
- **Skipped:** 0

## Detailed Fix Log

| # | File & Lines | Root Cause | Exact Change Made |
| :--- | :--- | :--- | :--- |
| 1 | `backend/src/main/java/com/codejudge/judge/CodeSecurityScanner.java` (`L12-L60`) | Literal `String.contains()` matching was bypassable with whitespace (`Runtime .getRuntime()`) or reflection (`Class.forName`). | Replaced literal substring lists with word-boundary / whitespace-tolerant `Pattern` regexes and added `Class.forName` to `JAVA_BLOCKED_PATTERNS`. |
| 2 | `backend/src/main/java/com/codejudge/judge/SandboxJudgeService.java` (`L143-L146`, `L219-L224`) | Non-zero exit code handling used `stdout.isBlank() ? stderr : stdout`, discarding `stderr` stack traces when `stdout` was non-empty. | Added `combineFailureOutput(stdout, stderr)` to always preserve `stderr` (and include `stdout` if both are non-blank). |
| 3 | `backend/src/main/java/com/codejudge/judge/JavaRunner.java` (`L16-L42`) | `PUBLIC_CLASS_NAME` matched `public class <Name>` inside comments or string literals, which could misname the `.java` file. | Added `COMMENTS_AND_STRINGS` stripping before matching `PUBLIC_CLASS_NAME` in `writeSource(...)`. |
| 4 | `backend/src/main/java/com/codejudge/judge/SandboxJudgeService.java` (`L111-L217`) | `compile()` and `runSingleTestCase()` duplicated `ExecutorService`, `readBoundedStream`, `waitFor`, and `killProcessTree` logic. | Extracted shared `executeProcess(ProcessBuilder, String, int)` returning `ProcessResult`. |
| 5 | `backend/src/main/java/com/codejudge/judge/SandboxJudgeService.java` (`L29-L47`) | Redundant `@PreDestroy`-managed `Executors.newVirtualThreadPerTaskExecutor()` alongside `JudgeExecutionManager`. | Replaced with a stateless `VIRTUAL_THREAD_RUNNER` (`runnable -> Thread.ofVirtual().start(runnable)`), removing the duplicate pool and `@PreDestroy` hook. |

## Build & Test Verification
Command run inside `backend/`:
```powershell
mvn test
```
Result:
- `CodeJudgeApplicationTests`: 1 passed
- `JudgeConcurrencyBenchmarkTest`: 1 passed
- `JudgeExecutionManagerTest`: 3 passed
- `SandboxEdgeCaseTest`: 5 passed
- `SandboxJudgeServiceTest`: 9 passed
- `SandboxSecurityTest`: 5 passed
- `TempDirJanitorTest`: 1 passed
- **Total:** `Tests run: 25, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)

## Remaining Risks / Manual Checks
- **OS-level sandboxing:** Static regex scanning (`CodeSecurityScanner`) is defense-in-depth only; untrusted student code in production should be executed inside an OS-level container/sandbox (unprivileged user, seccomp, disabled network, cgroup memory/CPU limits).
- **Local git branch:** Changes remain uncommitted on branch `tarun` (create `p1-judge` and commit excluding `backend/target/` and `backend/data/` when ready).
