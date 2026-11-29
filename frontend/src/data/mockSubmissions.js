export const MOCK_SUBMISSIONS = [
  {
    id: 42,
    problemId: 1,
    studentName: 'Alice',
    language: 'JAVA',
    verdict: 'ACCEPTED',
    executionTimeMs: 124,
    compileOutput: '',
    testCaseResults: [
      {
        testCaseId: 1,
        passed: true,
        verdict: 'ACCEPTED',
        executionTimeMs: 62,
        actualOutput: '0 1',
        expectedOutput: '0 1',
      },
      {
        testCaseId: 2,
        passed: true,
        verdict: 'ACCEPTED',
        executionTimeMs: 62,
        actualOutput: '1 2',
        expectedOutput: '1 2',
      },
    ],
  },
  {
    id: 43,
    problemId: 1,
    studentName: 'Bob',
    language: 'C',
    verdict: 'WRONG_ANSWER',
    executionTimeMs: 41,
    compileOutput: '',
    testCaseResults: [
      {
        testCaseId: 1,
        passed: true,
        verdict: 'ACCEPTED',
        executionTimeMs: 20,
        actualOutput: '0 1',
        expectedOutput: '0 1',
      },
      {
        testCaseId: 2,
        passed: false,
        verdict: 'WRONG_ANSWER',
        executionTimeMs: 21,
        actualOutput: '0 2',
        expectedOutput: '1 2',
      },
    ],
  },
  {
    id: 44,
    problemId: 2,
    studentName: 'Charlie',
    language: 'JAVA',
    verdict: 'COMPILATION_ERROR',
    executionTimeMs: 0,
    compileOutput:
      'Main.java:6: error: \';\' expected\n        System.out.println(a + b)\n                                 ^\n1 error',
    testCaseResults: [],
  },
];

const SESSION_SUBMISSIONS_KEY = 'codejudge_session_submissions';

export function loadSessionSubmissions() {
  try {
    const raw = window.localStorage.getItem(SESSION_SUBMISSIONS_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export function saveSessionSubmission(submission) {
  if (!submission || submission.id == null) return;
  try {
    const existing = loadSessionSubmissions().filter(
      (item) => item.id !== submission.id
    );
    const updated = [submission, ...existing].slice(0, 20);
    window.localStorage.setItem(SESSION_SUBMISSIONS_KEY, JSON.stringify(updated));
  } catch {
    // Ignore storage quota or restricted context errors
  }
}

export function createMockSubmissionResult({ problemId, studentName, language }) {
  const mockId = Math.floor(1000 + (Date.now() % 9000));
  return {
    id: mockId,
    problemId: Number(problemId),
    studentName: studentName.trim(),
    language,
    verdict: 'ACCEPTED',
    executionTimeMs: 98,
    compileOutput: '',
    testCaseResults: [
      {
        testCaseId: 1,
        passed: true,
        verdict: 'ACCEPTED',
        executionTimeMs: 49,
        actualOutput: '0 1',
        expectedOutput: '0 1',
      },
      {
        testCaseId: 2,
        passed: true,
        verdict: 'ACCEPTED',
        executionTimeMs: 49,
        actualOutput: '1 2',
        expectedOutput: '1 2',
      },
    ],
  };
}
