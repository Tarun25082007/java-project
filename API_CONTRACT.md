# CodeJudge API Contract

Base URL (local development): `http://localhost:8080`
CORS is enabled globally for `http://localhost:5173`.

---

## 1. List Problems

**Endpoint:** `GET /api/problems`

**Response (`200 OK`):**
```json
[
  {
    "id": 1,
    "title": "Two Sum",
    "difficulty": "EASY",
    "timeLimitMs": 2000,
    "memoryLimitMb": 256
  }
]
```

---

## 2. Get Problem Details

**Endpoint:** `GET /api/problems/{id}`

**Response (`200 OK`):**
```json
{
  "id": 1,
  "title": "Two Sum",
  "description": "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.",
  "difficulty": "EASY",
  "timeLimitMs": 2000,
  "memoryLimitMb": 256,
  "sampleTestCases": [
    {
      "id": 1,
      "input": "4\n2 7 11 15\n9",
      "expectedOutput": "0 1"
    }
  ]
}
```

---

## 3. Submit Code

**Endpoint:** `POST /api/submissions`

**Request Body:**
- `problemId` (`number`, required)
- `studentName` (`string`, required)
- `language` (`string`, required): `"JAVA"`, `"C"`, or `"PYTHON"` (backend supports all three; the student web UI currently exposes `"JAVA"` and `"C"`)
- `sourceCode` (`string`, required)

```json
{
  "problemId": 1,
  "studentName": "Alice",
  "language": "JAVA",
  "sourceCode": "import java.util.*; public class Main { public static void main(String[] args) { ... } }"
}
```

**Response (`201 Created` or `202 Accepted`):**
```json
{
  "id": 42,
  "problemId": 1,
  "studentName": "Alice",
  "language": "JAVA",
  "verdict": "PENDING"
}
```

---

## 4. Get Submission Result

**Endpoint:** `GET /api/submissions/{id}`

**Allowed `verdict` values:**
- `"PENDING"`
- `"ACCEPTED"`
- `"WRONG_ANSWER"`
- `"COMPILATION_ERROR"`
- `"TIME_LIMIT_EXCEEDED"`
- `"RUNTIME_ERROR"`

**Response (`200 OK`):**
```json
{
  "id": 42,
  "problemId": 1,
  "studentName": "Alice",
  "language": "JAVA",
  "verdict": "ACCEPTED",
  "executionTimeMs": 124,
  "compileOutput": "",
  "testCaseResults": [
    {
      "testCaseId": 1,
      "passed": true,
      "verdict": "ACCEPTED",
      "executionTimeMs": 62,
      "actualOutput": "0 1",
      "expectedOutput": "0 1"
    }
  ]
}
```

---

## 5. Get Plagiarism Report for a Problem

**Endpoint:** `GET /api/problems/{id}/plagiarism`

**Response (`200 OK`):**
Returns a list of flagged submission pairs:
```json
[
  {
    "submissionAId": 42,
    "submissionBId": 45,
    "studentA": "Alice",
    "studentB": "Bob",
    "similarityPercent": 92.5
  }
]
```

---

## 6. List Submissions

**Endpoint:** `GET /api/submissions` (returns up to 100 latest submissions) or `GET /api/submissions?problemId={id}`

**Response (`200 OK`):**
Returns an array of `SubmissionResultResponse` objects ordered newest first.
Note: For hidden test cases (`sample = false`), `actualOutput` and `expectedOutput` are masked as `"[hidden]"`.

---

## 7. Problem CRUD (Instructor)

- `POST /api/problems` (`201 Created`) — Create a problem (`title`, `description`, `difficulty` in `EASY|MEDIUM|HARD`, `timeLimitMs` in `100..15000`, `memoryLimitMb` in `16..1024`, at least 1 test case).
- `PUT /api/problems/{id}` (`200 OK`) — Update an existing problem.
- `DELETE /api/problems/{id}` (`204 No Content`) — Delete a problem and its associated submissions.

---

## 8. Error Responses

All errors follow a uniform JSON structure:
```json
{
  "timestamp": "2026-11-30T20:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Unsupported language: RUST. Supported languages: JAVA, C, PYTHON"
}
```
- `400 Bad Request` — Validation failure, malformed JSON, or invalid path/query parameter types.
- `404 Not Found` — Missing problem, submission, or demo preset.
- `503 Service Unavailable` — Judge execution queue capacity (`judge.max-queued-jobs`) reached.
- `500 Internal Server Error` — Sanitized unexpected server error.
