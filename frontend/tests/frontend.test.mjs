import assert from 'node:assert/strict';
import { afterEach, describe, it } from 'node:test';
import {
  getMockCodeComparison,
  getMockPlagiarismPairs,
  MOCK_PLAGIARISM_BY_PROBLEM,
} from '../src/data/mockPlagiarism.js';
import {
  getMockProblemDetail,
  MOCK_PROBLEM_DETAILS,
  MOCK_PROBLEMS,
} from '../src/data/mockProblems.js';
import {
  createMockSubmissionResult,
  MOCK_SUBMISSIONS,
} from '../src/data/mockSubmissions.js';
import {
  ApiError,
  createSubmission,
  getPlagiarismReport,
  getProblemById,
  getProblems,
  getSubmissionResult,
  getSubmissions,
} from '../src/services/api.js';
import {
  CODE_TEMPLATES,
  getLanguageConfig,
  SUPPORTED_LANGUAGES,
} from '../src/utils/codeTemplates.js';
import { getSimilarityLevel } from '../src/utils/similarity.js';

const originalFetch = globalThis.fetch;

afterEach(() => {
  globalThis.fetch = originalFetch;
});

function mockJsonResponse(status, body) {
  return async () => ({
    ok: status >= 200 && status < 300,
    status,
    headers: {
      get: (name) =>
        name.toLowerCase() === 'content-type' ? 'application/json' : null,
    },
    json: async () => body,
    text: async () => JSON.stringify(body),
  });
}

describe('CodeJudge templates and similarity helpers', () => {
  it('supports only JAVA and C languages with valid starter templates', () => {
    assert.deepEqual(
      SUPPORTED_LANGUAGES.map((l) => l.id),
      ['JAVA', 'C']
    );
    assert.match(CODE_TEMPLATES.JAVA, /public class Main/);
    assert.match(CODE_TEMPLATES.C, /int main\s*\(/);
    assert.equal(getLanguageConfig('C').monacoLanguage, 'c');
    assert.equal(getLanguageConfig('UNKNOWN').id, 'JAVA');
  });

  it('classifies similarity thresholds into LOW, MODERATE, and HIGH', () => {
    assert.equal(getSimilarityLevel(0).key, 'LOW');
    assert.equal(getSimilarityLevel(49.9).key, 'LOW');
    assert.equal(getSimilarityLevel(50).key, 'MODERATE');
    assert.equal(getSimilarityLevel(74.9).key, 'MODERATE');
    assert.equal(getSimilarityLevel(75).key, 'HIGH');
    assert.equal(getSimilarityLevel(92.5).key, 'HIGH');
  });
});

describe('Mock datasets match API contract DTOs', () => {
  it('matches ProblemSummaryResponse and ProblemDetailResponse fields', () => {
    assert.ok(MOCK_PROBLEMS.length >= 6);
    for (const p of MOCK_PROBLEMS) {
      assert.deepEqual(Object.keys(p).sort(), [
        'difficulty',
        'id',
        'memoryLimitMb',
        'timeLimitMs',
        'title',
      ]);
      const detail = getMockProblemDetail(p.id);
      assert.ok(detail, `Missing detail for mock problem ${p.id}`);
      assert.equal(typeof detail.description, 'string');
      assert.ok(Array.isArray(detail.sampleTestCases));
      assert.ok(detail.sampleTestCases.length >= 1);
    }
    assert.equal(Object.keys(MOCK_PROBLEM_DETAILS).length, MOCK_PROBLEMS.length);
  });

  it('matches SubmissionResultResponse and PlagiarismPairResponse fields', () => {
    for (const sub of MOCK_SUBMISSIONS) {
      assert.ok(sub.id);
      assert.ok(sub.problemId);
      assert.ok(['JAVA', 'C'].includes(sub.language));
      assert.ok(Array.isArray(sub.testCaseResults));
    }

    const createdMock = createMockSubmissionResult({
      problemId: '1',
      studentName: ' Alice ',
      language: 'JAVA',
    });
    assert.equal(createdMock.studentName, 'Alice');
    assert.equal(createdMock.problemId, 1);

    const pairs = getMockPlagiarismPairs(1);
    assert.ok(pairs.length > 0);
    for (const pair of Object.values(MOCK_PLAGIARISM_BY_PROBLEM).flat()) {
      assert.deepEqual(Object.keys(pair).sort(), [
        'similarityPercent',
        'studentA',
        'studentB',
        'submissionAId',
        'submissionBId',
      ]);
    }

    const forward = getMockCodeComparison(42, 45);
    const reversed = getMockCodeComparison(45, 42);
    assert.ok(forward);
    assert.ok(reversed);
    assert.equal(forward.codeA, reversed.codeB);
  });
});

describe('API service contract validation and error handling', () => {
  it('validates GET /api/problems response', async () => {
    globalThis.fetch = mockJsonResponse(200, [
      {
        id: 1,
        title: 'Target Sum Indices',
        difficulty: 'EASY',
        timeLimitMs: 2000,
        memoryLimitMb: 256,
      },
    ]);

    const list = await getProblems();
    assert.equal(list.length, 1);
    assert.equal(list[0].title, 'Target Sum Indices');
  });

  it('rejects malformed GET /api/problems/{id} payload', async () => {
    globalThis.fetch = mockJsonResponse(200, { id: 1, title: 'Broken' });
    await assert.rejects(() => getProblemById(1), (err) => {
      assert.ok(err instanceof ApiError);
      assert.equal(err.status, 502);
      return true;
    });
  });

  it('validates outgoing POST /api/submissions request before fetching', async () => {
    let called = false;
    globalThis.fetch = async () => {
      called = true;
      return {};
    };

    await assert.rejects(
      () =>
        createSubmission({
          problemId: 1,
          studentName: 'Alice',
          language: 'PYTHON',
          sourceCode: 'print(1)',
        }),
      (err) => err instanceof ApiError && err.status === 400
    );
    assert.equal(called, false);
  });

  it('handles POST /api/submissions and GET /api/submissions/{id}', async () => {
    globalThis.fetch = mockJsonResponse(201, {
      id: 42,
      problemId: 1,
      studentName: 'Alice',
      language: 'JAVA',
      verdict: 'PENDING',
    });
    const created = await createSubmission({
      problemId: 1,
      studentName: 'Alice',
      language: 'JAVA',
      sourceCode: 'public class Main {}',
    });
    assert.equal(created.id, 42);
    assert.equal(created.verdict, 'PENDING');

    globalThis.fetch = mockJsonResponse(200, {
      id: 42,
      problemId: 1,
      studentName: 'Alice',
      language: 'JAVA',
      verdict: 'ACCEPTED',
      executionTimeMs: 120,
      compileOutput: null,
      testCaseResults: [
        {
          testCaseId: 1,
          passed: true,
          verdict: 'ACCEPTED',
          executionTimeMs: 60,
          actualOutput: '0 1',
          expectedOutput: '0 1',
        },
      ],
    });
    const result = await getSubmissionResult(42);
    assert.equal(result.compileOutput, '');
    assert.equal(result.testCaseResults.length, 1);
  });

  it('preserves server GlobalExceptionHandler error messages and network errors', async () => {
    globalThis.fetch = mockJsonResponse(404, {
      timestamp: '2026-11-29T12:00:00',
      status: 404,
      error: 'Not Found',
      message: 'Problem not found with id: 999',
    });
    await assert.rejects(
      () => getPlagiarismReport(999),
      (err) =>
        err instanceof ApiError &&
        err.status === 404 &&
        err.message === 'Problem not found with id: 999'
    );

    globalThis.fetch = async () => {
      throw new TypeError('Failed to fetch');
    };
    await assert.rejects(
      () => getProblems(),
      (err) => err instanceof ApiError && err.isNetworkError === true
    );
  });

  it('validates GET /api/submissions and GET /api/submissions?problemId=1', async () => {
    const requestedUrls = [];
    globalThis.fetch = async (url) => {
      requestedUrls.push(url);
      return {
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => [
          {
            id: 55,
            problemId: 1,
            studentName: 'Alice',
            language: 'JAVA',
            verdict: 'ACCEPTED',
            executionTimeMs: 42,
            compileOutput: '',
            testCaseResults: [],
          },
        ],
      };
    };

    const all = await getSubmissions();
    assert.equal(all.length, 1);
    assert.equal(all[0].id, 55);
    assert.match(requestedUrls[0], /\/api\/submissions$/);

    const byProblem = await getSubmissions({ problemId: 1 });
    assert.equal(byProblem.length, 1);
    assert.match(requestedUrls[1], /\/api\/submissions\?problemId=1$/);

    await assert.rejects(
      () => getSubmissions({ problemId: -5 }),
      (err) => err instanceof ApiError && err.status === 400
    );
  });
});
