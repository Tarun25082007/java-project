# CodeJudge

An automated online code judging platform with a Spring Boot 3.4 (Java 21) backend, Virtual Thread sandbox execution engine, Winnowing-based plagiarism detector, and React + Vite + Monaco IDE frontend.

## Architecture

```mermaid
flowchart LR
    UI["React + Monaco Frontend"] -->|REST JSON| API["Spring Boot Controllers"]
    API --> Data["Data Layer (JPA / H2)"]
    Data -->|afterCommit| Queue["JudgeExecutionManager (Bounded Queue + Semaphore)"]
    Queue -->|Virtual Threads| Sandbox["SandboxJudgeService (Java / C / Python)"]
    Data --> Plag["Winnowing Plagiarism Engine"]
```

## Quickstart

### Prerequisites
- **Backend:** Java 21 (JDK), Maven 3.9+, `gcc` (optional for C judging), `python3`/`python` (optional for Python judging)
- **Frontend:** Node.js 20+ and npm

### Run Backend
```bash
cd backend
mvn spring-boot:run
```
Backend listens on `http://localhost:8080`.

### Run Frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend listens on `http://localhost:5173`.

## Verification & Tests

### Backend Tests
```bash
cd backend
mvn test
```

### Frontend Lint, Tests & Build
```bash
cd frontend
npm run lint && npm test && npm run build
```

## Production Sandboxing Note

`CodeSecurityScanner` provides static pre-execution filtering, `JavaRunner` enforces `-Xmx` heap caps, and `PythonRunner` runs with `-I` (isolated mode). However, **C and Python child processes do not have OS-level memory or syscall limits enforced by the JVM**. For untrusted multi-tenant production deployments, run the judge worker inside an OS-level container/sandbox (such as Docker with `--network=none`, `--memory`, `--pids-limit`, or `nsjail` + Linux `cgroups`).

Diagnostics endpoints (`/api/judge/*`) are disabled by default and must be explicitly enabled via `judge.diagnostics.enabled=true` only in trusted development environments.
