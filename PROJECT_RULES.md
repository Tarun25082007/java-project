# Project Ownership & Collaboration Rules

This repository is divided into strict ownership boundaries so all contributors can work in parallel without merge conflicts or unintended side effects.

## Folder Ownership

| Contributor | Assigned Folder(s) |
| :--- | :--- |
| **Person 1** | `backend/src/main/java/com/codejudge/judge/` |
| **Person 2** | `backend/src/main/java/com/codejudge/plagiarism/`<br>`backend/src/main/java/com/codejudge/data/` |
| **Person 3** | `frontend/` |

## Strict Rules

1. **Never edit files outside your assigned folder.**
2. **Never modify `backend/pom.xml`**, `backend/src/main/resources/application.properties`, or `CodeJudgeApplication.java`.
3. **Do not modify shared contracts unilaterally:** `API_CONTRACT.md` and `backend/src/main/java/com/codejudge/common/dto/` are shared across teams. Any change requires team-wide agreement.
4. **Tests:** Place unit/integration tests for your module under `backend/src/test/java/com/codejudge/<your-package>/` (for backend) or inside `frontend/` (for frontend).
