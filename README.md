# CodeJudge — Online Coding Judge & Plagiarism Detection Platform

CodeJudge is a full-stack competitive programming judge, isolated code execution sandbox, and academic integrity studio built with **Spring Boot 3.4 (Java 21)**, **PostgreSQL 16 / H2 + Flyway**, and **React 19 + Vite + Monaco Editor**.

## Architecture

```mermaid
flowchart LR
    UI["React 19 + Monaco IDE (Nginx)"] -->|"JWT Bearer + HttpOnly Refresh"| Sec["Spring Security 6 + RateLimitFilter"]
    UI -->|"EventSource SSE /api/submissions/{id}/stream"| Bus["SubmissionEventBus"]
    Sec --> Data["Problem / Submission / Auth Services"]
    Sec --> Plag["Winnowing Plagiarism Engine"]
    Data --> DB[("PostgreSQL 16 + Flyway / H2 Dev")]
    Data -->|"Atomic Semaphore Queue"| Judge["JudgeExecutionManager (Virtual Threads)"]
    Judge --> Exec{"SandboxExecutor"}
    Exec -->|"dev: process"| Proc["LocalProcessExecutor (Java / GCC / Python3)"]
    Exec -->|"prod: docker"| Dock["DockerSandboxExecutor (--network=none, --read-only, cgroups)"]
    Judge -->|"After Commit"| Bus
```

## Key Features

- **Stateless JWT Auth & RBAC**: Short-lived JWT access tokens with `HttpOnly; SameSite=Lax` refresh cookies (`STUDENT` and `INSTRUCTOR` roles), BCrypt password hashing, and sliding-window rate limiting (`429 Too Many Requests`) on `/api/submissions` and `/api/submissions/run`.
- **Isolated Multi-Language Sandbox**: Executes **Java 21**, **C (GCC)**, and **Python 3** via `SandboxExecutor` (`process` mode for local dev, `docker` mode for hardened container isolation with `--network=none`, `--read-only`, `--pids-limit=64`, `--memory`, `--cap-drop=ALL`, and non-root UID), atomic `Semaphore` queue bounding, and fail-closed hidden test case masking.
- **Real-Time Verdict Streaming**: Server-Sent Events (`GET /api/submissions/{id}/stream`) backed by `SubmissionEventBus` with automatic client polling fallback.
- **Line-Accurate Plagiarism Studio**: Tokenized winnowing k-gram detector with starter-template boilerplate exclusion, same-language grouping, matched line highlighting, Monaco `DiffEditor`, persisted instructor review workflow (`PENDING`, `CONFIRMED`, `DISMISSED`, notes), and CSV report export.
- **IDE & Instructor Studio**:
  - Coding Workspace with Markdown + KaTeX problem statements, `My Submissions` history tab, custom `stdin` runner, editor settings (`fontSize`, `tabSize`, `wordWrap`), `Ctrl+Enter` / `Ctrl+Shift+Enter` shortcuts, and resizable split panes.
  - Instructor Hub with Recharts analytics, live judge queue metrics, and full Problem + Sample/Hidden Test Case CRUD (`/instructor/problems/*`).
  - Global Leaderboard (`/leaderboard`) ranked by unique solved problems and average execution speed.

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java 21 (Virtual Threads), Spring Boot 3.4.5, Spring Security 6, JJWT 0.12.6, Spring Data JPA, Flyway |
| **Database** | H2 (dev profile), PostgreSQL 16 (prod profile) |
| **Frontend** | React 19, Vite, Tailwind CSS v4, Monaco Editor, React Markdown + KaTeX, Recharts, Sonner, Lucide Icons |
| **Deployment** | Multi-stage Dockerfiles, Nginx reverse proxy with SSE buffering disabled, Docker Compose |

## Local Development

### 1. Backend (`dev` profile with H2)
```bash
cd backend
mvn spring-boot:run
```
- Runs on `http://localhost:8080`
- H2 Console enabled in `dev` at `http://localhost:8080/h2-console`

### 2. Frontend
```bash
cd frontend
npm install
npm run dev
```
- Runs on `http://localhost:5173`
- Set `VITE_DEMO_MODE=true` only if you want offline mock fallbacks and demo quick-fill buttons enabled.

## Environment Variables (`prod` profile)

| Variable | Description | Default |
| :--- | :--- | :--- |
| `SPRING_PROFILES_ACTIVE` | Active Spring profile (`dev` or `prod`) | `dev` |
| `DB_URL` | PostgreSQL JDBC URL (required in `prod`) | — |
| `DB_USER` | PostgreSQL username | — |
| `DB_PASS` | PostgreSQL password | — |
| `JWT_SECRET` | Secret key for HMAC-SHA256 JWT signing (required & >= 32 bytes in `prod`) | Dev fallback only |
| `INSTRUCTOR_INVITE_CODE` | Invite code required to register as `INSTRUCTOR` (required in `prod`) | `""` |
| `APP_COOKIE_SECURE` | Set `Secure` attribute on `codejudge_refresh` cookie | `false` (`true` in `prod`) |
| `APP_CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `http://localhost:5173` |
| `JUDGE_SANDBOX_MODE` | `process` (local) or `docker` (isolated containers) | `process` |
| `JUDGE_RATE_LIMIT_PER_MINUTE` | Max submit/run requests per user/IP per minute | `20` |
| `JUDGE_MAX_RUN_TIMEOUT_SECONDS` | Hard upper ceiling (seconds) for per-problem `timeLimitMs` | `15` |
| `JUDGE_MAX_MEMORY_MB` | Hard upper ceiling (MB) for per-problem `memoryLimitMb` | `512` |

## Production Deployment (Docker Compose)

```bash
docker compose up --build -d
```

- **Frontend (Nginx)**: `http://localhost:3000`
- **Backend API**: `http://localhost:8080`
- **PostgreSQL 16**: Managed internal service with Flyway migrations (`V1__init_schema.sql`, `V2__seed_starter_problems.sql`).

## Running Tests

### Backend
```bash
mvn -f backend/pom.xml test
```

### Frontend
```bash
npm --prefix frontend run lint
npm --prefix frontend test
npm --prefix frontend run build
```

See [API_CONTRACT.md](API_CONTRACT.md) for the full REST & SSE endpoint reference.
