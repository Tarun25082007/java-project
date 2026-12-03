# Project Ownership & Collaboration Rules

This repository is divided into strict ownership boundaries so all contributors can work in parallel without merge conflicts or unintended side effects.

## Folder Ownership

| Contributor | Assigned Folder(s) |
| :--- | :--- |
| **Person 1** | `backend/src/main/java/com/codejudge/judge/` |
| **Person 2** | `backend/src/main/java/com/codejudge/plagiarism/`<br>`backend/src/main/java/com/codejudge/data/`<br>`backend/src/main/java/com/codejudge/labs/` |
| **Person 3** | `frontend/` |
| **Shared / Infra** | `backend/src/main/java/com/codejudge/auth/`<br>`backend/src/main/java/com/codejudge/common/dto/`<br>`backend/src/main/resources/db/migration/` |

## Strict Rules

1. **Coordinate shared changes:** Changes to `auth/`, `common/dto/`, `API_CONTRACT.md`, `db/migration/`, `backend/pom.xml`, `application*.properties`, or `CodeJudgeApplication.java` affect all modules and must be reviewed across contributors.
2. **Keep `API_CONTRACT.md` in sync:** Any new endpoint or DTO field in `common/dto/` must be documented in `API_CONTRACT.md` in the same PR.
3. **Tests:** Place unit/integration tests for your module under `backend/src/test/java/com/codejudge/<your-package>/` (for backend) or inside `frontend/tests/` (for frontend).
