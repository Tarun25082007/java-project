# CodeJudge API Contract

Base URL: `http://localhost:8080` (or proxied `/api/*` via Nginx in production)

## 1. Authentication (`/api/auth`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a `STUDENT` (or `INSTRUCTOR` with `inviteCode` when `app.auth.instructor-invite-code` is configured / in `prod`), sets `HttpOnly` `codejudge_refresh` cookie, returns `AuthResponse`. Rate-limited. |
| `POST` | `/api/auth/login` | Public | Authenticate email + password, sets `codejudge_refresh` cookie, returns `AuthResponse`. Rate-limited. |
| `POST` | `/api/auth/refresh` | Cookie | Rotates refresh cookie and returns a fresh `accessToken` + `user`. |
| `POST` | `/api/auth/logout` | Public | Clears `codejudge_refresh` cookie (`204 No Content`). |
| `GET` | `/api/auth/me` | Bearer | Returns `UserProfileResponse` for current user. |

## 2. Problems (`/api/problems` & `/api/admin`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/problems?search=&difficulty=&tag=` | Public / Optional Bearer | Returns `List<ProblemSummaryResponse>` enriched with `tags`, `acceptanceRate`, `totalSubmissions`, and `userStatus` (`SOLVED`/`ATTEMPTED`/`UNSOLVED`). |
| `GET` | `/api/problems/{id}` | Public / Optional Bearer | Returns `ProblemDetailResponse` with Markdown `description`, `constraints`, `starterCode`, and `sampleTestCases` only. |
| `GET` | `/api/admin/problems/{id}` | `INSTRUCTOR` | Returns `AdminProblemDetailResponse` including all hidden and sample test cases. |
| `POST` | `/api/problems` | `INSTRUCTOR` | Creates a problem with test cases, tags, constraints, and starter code (`201 Created`). |
| `PUT` | `/api/problems/{id}` | `INSTRUCTOR` | Diff-updates problem and test cases in-place preserving existing `TestCase` IDs. |
| `DELETE` | `/api/problems/{id}` | `INSTRUCTOR` | Deletes a problem and cascades submissions (`204 No Content`). |
| `GET` | `/api/admin/analytics` | `INSTRUCTOR` | Returns `AnalyticsOverviewResponse` with verdict counts, per-problem acceptance, and `JudgeMetrics`. |

## 3. Submissions, Run & SSE (`/api/submissions`, `/api/leaderboard`)

Rate-limited per authenticated user/IP on `POST /api/submissions` and `POST /api/submissions/run` (`429 Too Many Requests` + `Retry-After`).

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/submissions` | Bearer | Queues async judge evaluation (`JAVA`, `C`, `PYTHON`), binds owner from JWT (`201 Created`). |
| `POST` | `/api/submissions/run` | Bearer | Runs code against sample cases or `customInput` without DB persistence or holding JDBC connections. |
| `GET` | `/api/submissions/{id}` | Bearer | Returns `SubmissionResultResponse` (hidden test cases masked as `[hidden]`; `sourceCode` restricted to owner or `INSTRUCTOR`). |
| `GET` | `/api/submissions/{id}/stream` | Bearer / `?token=` | `text/event-stream` pushing `VERDICT_UPDATE` events via `SubmissionEventBus` (owner or `INSTRUCTOR` only; `sourceCode` redacted for non-owners). |
| `GET` | `/api/submissions?problemId=&verdict=&language=&mine=&page=0&size=20` | Bearer | Returns `PageResponse<SubmissionSummaryResponse>`. |
| `GET` | `/api/leaderboard` | Public | Returns `List<LeaderboardEntryResponse>` ranked by unique solved problems and avg runtime. |

## 4. Plagiarism Detection (`/api/problems/{id}/plagiarism`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/problems/{id}/plagiarism?crossLanguage=false` | `INSTRUCTOR` | Returns `List<PlagiarismPairResponse>` with boilerplate exclusion, language grouping, and review status. |
| `GET` | `/api/problems/{id}/plagiarism/compare?submissionAId=&submissionBId=` | `INSTRUCTOR` | Returns `PlagiarismCompareResponse` with `codeA`, `codeB`, `matchedLinesA`, `matchedLinesB`, and review metadata. |
| `PUT` | `/api/problems/{id}/plagiarism/review` | `INSTRUCTOR` | Persists review (`PENDING`, `CONFIRMED`, `DISMISSED`, `notes`) and returns `PlagiarismReviewResponse` (`id`, `problemId`, `submissionAId`, `submissionBId`, `status`, `notes`, `reviewedBy`, `updatedAt`). |

## 5. Judge Telemetry (`/api/judge`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/judge/metrics` | `INSTRUCTOR` | Returns live `JudgeMetrics.MetricsSnapshot` (`activeJobs`, `queuedJobs`, verdict counters). |
| `POST` | `/api/judge/dry-run` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | Ad-hoc sandbox dry run. |
