# CodeJudge — Online Coding Judge, Timed Labs & Integrity Studio

CodeJudge is a full-stack competitive programming judge, isolated code execution sandbox, timed lab platform, and academic integrity studio built with **Spring Boot 3.4.5 (Java 21)**, **PostgreSQL 16 / H2 + Flyway**, and **React 19 + Vite 8 + Monaco Editor**.

## Architecture

```mermaid
flowchart LR
    UI["React 19 + Monaco IDE (Unprivileged Nginx)"] -->|"JWT Bearer + HttpOnly Refresh"| Sec["Spring Security 6 + RateLimitFilter"]
    UI -->|"EventSource SSE /api/submissions/{id}/stream"| Bus["SubmissionEventBus"]
    Sec --> Data["Problem / Submission / Lab / Auth Services"]
    Sec --> Plag["Winnowing + Telemetry Integrity Engine"]
    Data --> DB[("PostgreSQL 16 + Flyway V1–V7 / H2 Dev")]
    Data -->|"Atomic Semaphore Queue"| Judge["JudgeExecutionManager (Virtual Threads)"]
    Judge --> Exec{"SandboxExecutor"}
    Exec -->|"dev: process"| Proc["LocalProcessExecutor (Sanitized Env)"]
    Exec -->|"prod: docker"| Dock["DockerSandboxExecutor (--network=none, --read-only, cgroups)"]
    Judge -->|"After Commit"| Bus
```

## Key Features

- **Stateless JWT Auth & Token Revocation**: Short-lived JWT access tokens + `HttpOnly; SameSite=Lax` refresh cookies (`STUDENT` and `INSTRUCTOR` roles), strict per-user `"ver"` `tokenVersion` claim validation & revocation on logout, BCrypt hashing, and `ReentrantLock`-backed sliding-window rate limiting (`429 Too Many Requests`).
- **Isolated Multi-Language Sandbox**: Executes **Java 21**, **C (GCC)**, and **Python 3** via `SandboxExecutor` (`process` mode for local dev with stripped env vars, `docker` mode with `codejudge-sandbox:latest` `--network=none`, `--read-only`, `--pids-limit=64`, `--memory`, `--cap-drop=ALL`, shared `/tmp/codejudge-work` mount, and non-root UID), supporting `STANDARD`, `DEBUGGING`, and `PARTIAL` problems with hidden evaluation harnesses.
- **Timed Coding Labs & Exam Mode (`/labs`)**: Scheduled lab windows (`UPCOMING`/`ACTIVE`/`ENDED`), constant-time access-code enrollment, language locks, real-time countdowns, `hideVerdictsUntilEnd` exam-mode verdict masking (across both REST and SSE), server-side bypass prevention when `labId` is omitted or via `/api/submissions/run`, and Instructor Integrity Triage (`/labs/:id` triage table).
- **Real-Time Verdict Streaming**: Server-Sent Events (`GET /api/submissions/{id}/stream`) backed by `SubmissionEventBus` with automatic client polling fallback.
- **Plagiarism & Behavioral Integrity Studio**: Precomputed Winnowing k-gram fingerprinting with starter-template boilerplate exclusion, cross-language mode, connected-component collusion clusters, bounded 256-entry LRU report cache, chronological student attempt timelines, editor behavioral telemetry (`codingDurationMs`, `keystrokeCount`, `pasteCount`, `pastedChars`, `tabBlurCount`), combined risk scoring, Monaco `DiffEditor`, persisted review workflow, and formula-safe CSV export.
- **IDE & Instructor Studio**: Route-lazy React 19 workspace with ref-backed `MonacoCodeEditor` (zero workspace re-render per keystroke) and per-user scoped editor drafts, Markdown + KaTeX statements, collapsible topic tag filtering, `My Submissions` history tab, custom `stdin` runner, Recharts analytics, live judge metrics, seeded DSA problem catalog & interactive labs, and full Problem/Lab CRUD.

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21 (Virtual Threads), Spring Boot 3.4.5, Spring Security 6, JJWT 0.12.6, Spring Data JPA, Flyway |
| **Database** | H2 (dev profile), PostgreSQL 16 (prod profile) |
| **Frontend** | React 19, Vite 8, Tailwind CSS v4, Monaco Editor, React Markdown + KaTeX, Recharts, Sonner, Lucide Icons |
| **Deployment** | Multi-stage Dockerfiles (non-root backend + unprivileged Nginx), `sandbox/Dockerfile`, Docker Compose, GitHub Actions CI |

## Local Development

### Quick Start (Windows)
Run `start-dev.bat` from the repository root (auto-detects `mvn` / `JAVA_HOME` or falls back to IntelliJ IDEA's bundled Maven & JDK 21 JBR).

### 1. Backend (`dev` profile with H2)
```bash
cd backend
mvn spring-boot:run
```
- Runs on `http://localhost:8080` (requires **JDK 21+** and Maven).
- H2 Console enabled in `dev` at `http://localhost:8080/h2-console`.

### 2. Frontend
```bash
cd frontend
npm install
npm run dev
```
- Runs on `http://localhost:5173`.
- Copy `frontend/.env.example` to `frontend/.env` and set `VITE_DEMO_MODE=true` only if offline demo fallbacks are desired.

## Environment Variables

| Variable | Description | Default |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`dev` or `prod`) | `dev` |
| `DB_URL` | PostgreSQL JDBC URL (required in `prod`) | — |
| `DB_USER` | PostgreSQL username | — |
| `DB_PASS` | PostgreSQL password (required in `prod` / Compose) | — |
| `JWT_SECRET` | HMAC-SHA256 signing key (required, non-placeholder, >= 32 bytes in `prod`) | Dev fallback only |
| `JWT_ACCESS_TTL_MS` | Access token TTL in milliseconds | `900000` (15m) |
| `JWT_REFRESH_TTL_MS` | Refresh token TTL in milliseconds | `604800000` (7d) |
| `INSTRUCTOR_INVITE_CODE` | Instructor Code required for `INSTRUCTOR` registration (required in `prod`) | `123456` (dev fallback) |
| `APP_COOKIE_SECURE` | Set `Secure` attribute on `codejudge_refresh` cookie | `false` (`true` in `prod`) |
| `APP_CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `http://localhost:5173` |
| `APP_AUTH_RATE_LIMIT_PER_MINUTE` | Max auth/lab-join requests per IP per minute | `15` |
| `JUDGE_SANDBOX_MODE` | `process` (local dev) or `docker` (isolated containers) | `process` (`docker` in `prod`) |
| `JUDGE_DOCKER_IMAGE` | Docker image used when `JUDGE_SANDBOX_MODE=docker` | `codejudge-sandbox:latest` |
| `DOCKER_GID` | Host `docker` group GID passed to `backend` Compose `group_add` for socket access | `999` |
| `JUDGE_DIAGNOSTICS_ENABLED` | Enable `/api/judge/dry-run` & `/demo-presets` | `false` (`true` in `dev`) |
| `JUDGE_RATE_LIMIT_PER_MINUTE` | Max submit/run requests per user/IP per minute | `20` |
| `JUDGE_MAX_RUN_TIMEOUT_SECONDS` | Hard upper ceiling (seconds) for per-problem `timeLimitMs` | `15` |
| `JUDGE_MAX_MEMORY_MB` | Hard upper ceiling (MB) for per-problem `memoryLimitMb` | `512` |
| `JUDGE_MAX_SUBMISSION_WALL_SECONDS` | Hard wall-clock ceiling (seconds) per submission | `30` |
| `JUDGE_FAIL_FAST_ON_TLE` | Stop executing remaining cases after first TLE | `true` |

## Production Deployment (Docker Compose)

1. Build the isolated sandbox image (required when `JUDGE_SANDBOX_MODE=docker`):
   ```bash
   docker compose --profile sandbox-build build sandbox-image
   ```
2. Export required secrets (`DB_PASS`, `JWT_SECRET`, `INSTRUCTOR_INVITE_CODE`) and optionally `DOCKER_GID` (matching your host `stat -c '%g' /var/run/docker.sock`), then start the stack:
   ```bash
   docker compose up --build -d
   ```

- **Frontend (Unprivileged Nginx)**: `http://localhost:3000` (with CSP/security headers via `frontend/nginx-security-headers.conf`)
- **Backend API (localhost-bound)**: `http://127.0.0.1:8080` (mounts `/var/run/docker.sock` and `/tmp/codejudge-work` via `-Djava.io.tmpdir=/tmp/codejudge-work` for Docker sandbox-in-Docker)
- **PostgreSQL 16**: Internal service managed via Flyway migrations (`V1`–`V7`, including `V7` duplicate-testcase cleanup and `prod` lab seeding).

## Running Tests

### Backend (`125` JUnit 5 / MockMvc tests)
```bash
mvn -f backend/pom.xml test
```
> On Windows, if your default `PATH` uses an older JDK or lacks `mvn`, run `start-dev.bat` or set `JAVA_HOME` to JDK 21+ (e.g., IntelliJ IDEA's bundled `jbr` and `mvn.cmd`).

### Frontend (`29` unit/contract tests + `oxlint` + Vite build)
```bash
npm --prefix frontend run lint
npm --prefix frontend test
npm --prefix frontend run build
```

See [API_CONTRACT.md](API_CONTRACT.md) for the full REST & SSE endpoint reference.
