# CodeJudge — Online Coding Judge & Plagiarism Detection Platform

CodeJudge is a full-stack competitive programming judge, isolated code execution sandbox, and academic integrity studio built with **Spring Boot 3.4 (Java 21)**, **PostgreSQL / H2 + Flyway**, and **React 19 + Vite + Monaco Editor**.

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

- **Stateless JWT Auth & RBAC**: Short-lived access tokens + `HttpOnly SameSite=Lax` refresh cookies with `STUDENT` and `INSTRUCTOR` roles and sliding-window rate limiting on `/api/submissions*`.
- **Isolated Multi-Language Sandbox**: Supports **Java 21**, **C (GCC)**, and **Python 3** via `SandboxExecutor` (`process` mode for local dev, `docker` mode for hardened container isolation), atomic `Semaphore` queue bounding, and fail-closed hidden test case masking.
- **Real-Time Verdict Streaming**: `SseEmitter` (`GET /api/submissions/{id}/stream`) with automatic client polling fallback.
- **Line-Accurate Plagiarism Studio**: Tokenized winnowing detector with boilerplate starter-code exclusion, same-language grouping, matched line highlighting, Monaco `DiffEditor`, persisted instructor reviews (`CONFIRMED` / `DISMISSED`), and CSV export.
- **Instructor Problem Studio & Analytics**: Full problem & test-case CRUD (`/instructor/problems/*`), Markdown + KaTeX statements, Recharts analytics, and live judge queue metrics.

## Local Development

### Backend (H2 Dev Profile)
```bash
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm run dev
```

## Production Deployment (Docker Compose)

```bash
docker compose up --build -d
```

- **Frontend (Nginx)**: `http://localhost:3000`
- **Backend API**: `http://localhost:8080`
- **PostgreSQL 16**: Managed internal service with Flyway migrations (`V1__init_schema.sql`, `V2__seed_starter_problems.sql`).
