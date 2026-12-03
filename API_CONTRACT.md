# CodeJudge API Contract

Base URL: `http://localhost:8080` (or proxied `/api/*` via Nginx in production)

## 1. Authentication (`/api/auth`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a `STUDENT` (or `INSTRUCTOR` with `inviteCode` when `app.auth.instructor-invite-code` is configured / in `prod`), sets `HttpOnly` `codejudge_refresh` cookie, returns `AuthResponse`. Rate-limited (`15/min` per IP -> `429` + `Retry-After`). |
| `POST` | `/api/auth/login` | Public | Authenticate email + password, sets `HttpOnly` `codejudge_refresh` cookie, returns `AuthResponse`. Rate-limited (`15/min` per IP -> `429` + `Retry-After`). |
| `POST` | `/api/auth/refresh` | Cookie | Rotates refresh cookie and returns a fresh `accessToken` + `user` (validates `tokenVersion`). Rate-limited (`15/min` per IP). |
| `POST` | `/api/auth/logout` | Public / Optional Bearer | Revokes active tokens by incrementing `tokenVersion` when authenticated and clears `codejudge_refresh` cookie (`204 No Content`). |
| `GET` | `/api/auth/me` | Bearer | Returns `UserProfileResponse` (`id`, `username`, `email`, `displayName`, `role`) for current user. |

## 2. Problems (`/api/problems` & `/api/admin`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/problems?search=&difficulty=&tag=` | Public / Optional Bearer | Returns `List<ProblemSummaryResponse>` enriched with `tags`, `acceptanceRate`, `totalSubmissions`, `userStatus` (`SOLVED`/`ATTEMPTED`/`UNSOLVED`; accepted submissions in active `hideVerdictsUntilEnd` labs are excluded from `SOLVED` until `endTime`), and `problemType` (`STANDARD` \| `DEBUGGING` \| `PARTIAL`). |
| `GET` | `/api/problems/{id}` | Public / Optional Bearer | Returns `ProblemDetailResponse` with Markdown `description`, `constraints`, `starterCode`, `problemType`, and `sampleTestCases` only (`userStatus` excludes active exam-mode lab `ACCEPTED` submissions until `endTime`). |
| `GET` | `/api/admin/problems/{id}` | `INSTRUCTOR` | Returns `AdminProblemDetailResponse` including `problemType`, `harnessCode` (`Map<String, String>`), and all hidden + sample test cases. |
| `POST` | `/api/problems` | `INSTRUCTOR` | Creates a problem (`timeLimitMs` 100–15000, `memoryLimitMb` 16–1024, `problemType`, `starterCode`, `harnessCode`, `testCases`) (`201 Created`). |
| `PUT` | `/api/problems/{id}` | `INSTRUCTOR` | Diff-updates problem and test cases in-place preserving existing `TestCase` IDs and evicts plagiarism cache after commit. |
| `DELETE` | `/api/problems/{id}` | `INSTRUCTOR` | Deletes lab problem links, plagiarism reviews, submissions, and the problem (`204 No Content`). |
| `GET` | `/api/admin/analytics` | `INSTRUCTOR` | Returns `AnalyticsOverviewResponse` with verdict counts, per-problem acceptance, and `JudgeMetrics`. |

## 3. Submissions, Run & SSE (`/api/submissions`, `/api/leaderboard`)

Rate-limited per authenticated user/IP on `POST /api/submissions` and `POST /api/submissions/run` (`20/min` -> `429 Too Many Requests` + `Retry-After`).

Supported verdicts: `PENDING`, `SUBMITTED` (masked during active lab exam mode), `ACCEPTED`, `WRONG_ANSWER`, `COMPILATION_ERROR`, `TIME_LIMIT_EXCEEDED`, `RUNTIME_ERROR`, `SYSTEM_ERROR` (judge queue overloaded).

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/submissions` | Bearer | Queues async judge evaluation (`JAVA`, `C`, `PYTHON`) with optional `labId` and behavioral `telemetry` (`codingDurationMs`, `keystrokeCount`, `pasteCount`, `pastedChars`, `largestPasteChars`, `tabBlurCount`). Binds owner from JWT (`201 Created`). |
| `POST` | `/api/submissions/run` | Bearer | Runs code against sample cases or `customInput` without DB persistence or holding JDBC connections. Returns `503 Service Unavailable` when judge queue is full. |
| `GET` | `/api/submissions/{id}` | Bearer (Owner or `INSTRUCTOR`) | Returns `SubmissionResultResponse` (hidden test cases masked as `[hidden]`; `telemetry` visible to `INSTRUCTOR` only; verdict masked as `SUBMITTED` for students during `hideVerdictsUntilEnd` labs). |
| `GET` | `/api/submissions/{id}/stream` | Bearer / `?token=` (Owner or `INSTRUCTOR`) | `text/event-stream` pushing `VERDICT_UPDATE` events via `SubmissionEventBus` (redacts `telemetry` for non-instructors and masks exam-mode lab verdicts as `SUBMITTED` for students). |
| `GET` | `/api/submissions?problemId=&verdict=&language=&mine=&page=0&size=20` | Bearer | Returns `PageResponse<SubmissionSummaryResponse>` (students are restricted to their own submissions; includes `integrityScore` and `integrityLevel` for `INSTRUCTOR`). |
| `GET` | `/api/leaderboard` | Public | Returns `List<LeaderboardEntryResponse>` ranked by unique solved problems and avg runtime (excludes `ACCEPTED` submissions belonging to active `hideVerdictsUntilEnd` labs until `endTime`). |

## 4. Labs & Assessments (`/api/labs`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/labs` | Authenticated | Returns `List<LabSummaryResponse>` (`status`: `UPCOMING` \| `ACTIVE` \| `ENDED`, `allowedLanguages`, `hideVerdictsUntilEnd`, `requiresAccessCode`, `joined`, `problemCount`, `enrolledCount`). |
| `GET` | `/api/labs/{id}` | Authenticated | Returns `LabDetailResponse` (`accessCode` visible only to `INSTRUCTOR`; `problems` populated only when `joined` or `INSTRUCTOR`; while `hideVerdictsUntilEnd` is active before `endTime`, student `problems[].userStatus` is masked as `ATTEMPTED` instead of `SOLVED`). |
| `POST` | `/api/labs/{id}/join` | Authenticated | Enrolls current user (validates `JoinLabRequest.accessCode` in constant time when required). Rate-limited (`15/min`) using an isolated `join:user:<id>` bucket separate from `sub:user:<id>`. Returns `LabDetailResponse`. |
| `POST` | `/api/labs` | `INSTRUCTOR` | Creates a timed lab (`CreateLabRequest`: `title`, `courseCode`, `description`, `accessCode`, `startTime`, `endTime`, `allowedLanguages`, `hideVerdictsUntilEnd`, `problems`) (`201 Created`). |
| `PUT` | `/api/labs/{id}` | `INSTRUCTOR` | Updates lab configuration and assigned problems. |
| `DELETE` | `/api/labs/{id}` | `INSTRUCTOR` | Unlinks submissions, deletes enrollments, and removes lab (`204 No Content`). |
| `GET` | `/api/labs/{id}/triage` | `INSTRUCTOR` | Returns `LabTriageResponse` with per-student grades, behavioral risk (`maxIntegrityScore`, `integrityLevel`), max pairwise similarity, and `triageStatus` (`HIGH_RISK` \| `REVIEW_NEEDED` \| `CLEAN`). |

## 5. Plagiarism & Integrity Studio (`/api/problems/{id}/plagiarism`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/problems/{id}/plagiarism?crossLanguage=false` | `INSTRUCTOR` | Returns `List<PlagiarismPairResponse>` including `combinedRiskScore`, `telemetryA`, `telemetryB` (`SubmissionTelemetrySummary`), boilerplate exclusion, language grouping, and review status. |
| `GET` | `/api/problems/{id}/plagiarism/compare?submissionAId=&submissionBId=` | `INSTRUCTOR` | Returns `PlagiarismCompareResponse` with `codeA`, `codeB`, `languageA`, `languageB`, `similarityPercent`, `combinedRiskScore`, `telemetryA`, `telemetryB`, `matchedLinesA`, `matchedLinesB`, and review metadata. |
| `GET` | `/api/problems/{id}/plagiarism/clusters?threshold=75&crossLanguage=false` | `INSTRUCTOR` | Returns `List<CollusionClusterResponse>` connected-component collusion rings above `threshold`. |
| `GET` | `/api/problems/{id}/plagiarism/timelines?submissionAId=&submissionBId=` | `INSTRUCTOR` | Returns `SubmissionTimelineResponse` chronological attempt histories (`AttemptNode` with `abruptJump` / `jumpReason`) for both students. |
| `PUT` | `/api/problems/{id}/plagiarism/review` | `INSTRUCTOR` | Persists review (`PENDING`, `CONFIRMED`, `DISMISSED`, `notes`) and returns `PlagiarismReviewResponse` (`id`, `problemId`, `submissionAId`, `submissionBId`, `status`, `notes`, `reviewedBy`, `updatedAt`). |

## 6. Judge Telemetry & Diagnostics (`/api/judge`, `/actuator/health`)

| Method | Path | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/judge/metrics` | `INSTRUCTOR` | Returns live `JudgeMetrics.MetricsSnapshot` (`activeJobs`, `queuedJobs`, verdict counters). |
| `POST` | `/api/judge/dry-run` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | Ad-hoc sandbox dry run. |
| `GET` | `/api/judge/demo-presets` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | Lists built-in judge diagnostic presets. |
| `POST` | `/api/judge/demo-presets/{presetName}` | `INSTRUCTOR` + `judge.diagnostics.enabled=true` | Runs a named diagnostic preset. |
| `GET` | `/actuator/health` | Public | Spring Boot health probe endpoint. |

## 7. Error Response Format (`GlobalExceptionHandler`)

Errors return JSON `{ "timestamp": "...", "status": 4xx|5xx, "error": "...", "message": "...", "fields"?: { ... } }` across `400`, `401`, `403`, `404`, `503` (judge queue overloaded), and `500`.
