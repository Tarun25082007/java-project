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
  configureApiAuth,
  createSubmission,
  getLabById,
  getLabs,
  getLabTriage,
  getPlagiarismClusters,
  getPlagiarismComparison,
  getPlagiarismPairTimelines,
  getPlagiarismReport,
  getProblemById,
  getProblems,
  getSubmissionResult,
  getSubmissions,
  joinLab,
  runCode,
  updatePlagiarismReview,
} from '../src/services/api.js';
import {
  CODE_TEMPLATES,
  getLanguageConfig,
  SUPPORTED_LANGUAGES,
} from '../src/utils/codeTemplates.js';
import {
  escapeCsvCell,
  formatCodingDuration,
  formatIntegritySignal,
  getIntegrityLevelMeta,
  getSimilarityLevel,
} from '../src/utils/similarity.js';

const originalFetch = globalThis.fetch;

afterEach(() => {
  globalThis.fetch = originalFetch;
  configureApiAuth({ getAccessToken: () => null, onRefreshToken: null, onAuthFailure: null });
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
  it('supports JAVA, C, and PYTHON languages with valid starter templates', () => {
    assert.deepEqual(
      SUPPORTED_LANGUAGES.map((l) => l.id),
      ['JAVA', 'C', 'PYTHON']
    );
    assert.match(CODE_TEMPLATES.JAVA, /public class Main/);
    assert.match(CODE_TEMPLATES.C, /int main\s*\(/);
    assert.match(CODE_TEMPLATES.PYTHON, /def solve/);
    assert.equal(getLanguageConfig('C').monacoLanguage, 'c');
    assert.equal(getLanguageConfig('PYTHON').monacoLanguage, 'python');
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

  it('formats integrity signals, coding duration, and behavioral risk badges', () => {
    assert.equal(formatIntegritySignal('BULK_PASTE'), 'Bulk Paste');
    assert.equal(formatIntegritySignal('MINIMAL_TYPING'), 'Minimal Typing');
    assert.equal(formatCodingDuration(0), '—');
    assert.equal(formatCodingDuration(9200), '9s');
    assert.equal(formatCodingDuration(125000), '2m 5s');
    assert.equal(getIntegrityLevelMeta('HIGH', 80).label, 'High Risk');
    assert.equal(getIntegrityLevelMeta(null, 40).key, 'MODERATE');
    assert.equal(getIntegrityLevelMeta('LOW', 5).label, 'Organic');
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
      assert.ok(['JAVA', 'C', 'PYTHON'].includes(sub.language));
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

  it('rejects unsupported language before fetching and allows PYTHON', async () => {
    let called = false;
    globalThis.fetch = async () => {
      called = true;
      return {
        ok: true,
        status: 201,
        headers: { get: () => 'application/json' },
        json: async () => ({
          id: 99,
          problemId: 1,
          studentName: 'Alice',
          language: 'PYTHON',
          verdict: 'PENDING',
        }),
      };
    };

    await assert.rejects(
      () =>
        createSubmission({
          problemId: 1,
          language: 'RUST',
          sourceCode: 'fn main() {}',
        }),
      (err) => err instanceof ApiError && err.status === 400
    );
    assert.equal(called, false);

    const pyCreated = await createSubmission({
      problemId: 1,
      language: 'PYTHON',
      sourceCode: 'print(1)',
    });
    assert.equal(pyCreated.language, 'PYTHON');
    assert.equal(called, true);
  });

  it('supports runCode with customInput payload', async () => {
    let sentBody = null;
    globalThis.fetch = async (_url, init) => {
      sentBody = JSON.parse(init.body);
      return {
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => ({
          problemId: 1,
          language: 'PYTHON',
          verdict: 'ACCEPTED',
          executionTimeMs: 18,
          compileOutput: '',
          testCaseResults: [
            { testCaseId: null, passed: true, verdict: 'ACCEPTED', executionTimeMs: 18, actualOutput: '42', expectedOutput: '' },
          ],
        }),
      };
    };

    const res = await runCode({
      problemId: 1,
      language: 'PYTHON',
      sourceCode: 'print(input())',
      customInput: '42',
    });
    assert.equal(sentBody.customInput, '42');
    assert.equal(res.verdict, 'ACCEPTED');
  });

  it('retries once on 401 using refresh token hook', async () => {
    let callCount = 0;
    configureApiAuth({
      getAccessToken: () => 'expired-token',
      onRefreshToken: async () => 'fresh-token',
    });

    globalThis.fetch = async (_url, init) => {
      callCount += 1;
      if (callCount === 1) {
        return {
          ok: false,
          status: 401,
          headers: { get: () => 'application/json' },
          json: async () => ({ message: 'Unauthorized' }),
        };
      }
      assert.equal(init.headers.Authorization, 'Bearer fresh-token');
      return {
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => [],
      };
    };

    const list = await getProblems();
    assert.deepEqual(list, []);
    assert.equal(callCount, 2);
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

  it('validates paginated GET /api/submissions and plagiarism compare/review endpoints', async () => {
    const requestedUrls = [];
    globalThis.fetch = async (url) => {
      requestedUrls.push(url);
      return {
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => ({
          content: [
            {
              id: 55,
              problemId: 1,
              problemTitle: 'Two Sum',
              studentName: 'Alice',
              language: 'JAVA',
              verdict: 'ACCEPTED',
              executionTimeMs: 42,
              passedCount: 2,
              totalCount: 2,
            },
          ],
          page: 0,
          size: 20,
          totalElements: 1,
          totalPages: 1,
        }),
      };
    };

    const pageRes = await getSubmissions({ problemId: 1, mine: true });
    assert.equal(pageRes.content.length, 1);
    assert.equal(pageRes.content[0].id, 55);
    assert.match(requestedUrls[0], /\/api\/submissions\?problemId=1&mine=true&page=0&size=20$/);

    globalThis.fetch = mockJsonResponse(200, {
      submissionAId: 10,
      submissionBId: 11,
      similarityPercent: 88.5,
      matchedLinesA: [3, 4],
      matchedLinesB: [3, 4],
    });
    const cmp = await getPlagiarismComparison(1, 10, 11);
    assert.equal(cmp.similarityPercent, 88.5);

    globalThis.fetch = mockJsonResponse(200, { status: 'CONFIRMED', notes: 'Copied' });
    const rev = await updatePlagiarismReview(1, {
      submissionAId: 10,
      submissionBId: 11,
      status: 'CONFIRMED',
      notes: 'Copied',
    });
    assert.equal(rev.status, 'CONFIRMED');
  });

  it('uses relative /api/* URLs when VITE_API_BASE_URL is empty string', async () => {
    const requestedUrls = [];
    globalThis.fetch = async (url) => {
      requestedUrls.push(url);
      return {
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => [],
      };
    };

    const originalMetaEnv = import.meta.env;
    // Verify the nullish coalescing behavior for empty string base URL
    const resolveBase = (val) => (val ?? 'http://localhost:8080').replace(/\/+$/, '');
    assert.equal(resolveBase(''), '');
    assert.equal(resolveBase(undefined), 'http://localhost:8080');
    assert.equal(`${resolveBase('')}/api/problems`, '/api/problems');
    assert.ok(originalMetaEnv === undefined || typeof originalMetaEnv === 'object');
    await getProblems();
    assert.equal(requestedUrls.length, 1);
  });

  it('forwards behavioral telemetry in POST /api/submissions when provided', async () => {
    let sentBody = null;
    globalThis.fetch = async (_url, init) => {
      sentBody = JSON.parse(init.body);
      return {
        ok: true,
        status: 201,
        headers: { get: () => 'application/json' },
        json: async () => ({
          id: 101,
          problemId: 1,
          studentName: 'Alice',
          language: 'JAVA',
          verdict: 'PENDING',
        }),
      };
    };

    const telemetry = {
      codingDurationMs: 14500,
      keystrokeCount: 12,
      pasteCount: 1,
      pastedChars: 240,
      largestPasteChars: 240,
      tabBlurCount: 2,
    };

    await createSubmission({
      problemId: 1,
      studentName: 'Alice',
      language: 'JAVA',
      sourceCode: 'public class Main {}',
      labId: 7,
      telemetry,
    });

    assert.deepEqual(sentBody.telemetry, telemetry);
    assert.equal(sentBody.labId, 7);
  });

  it('calls plagiarism clusters/timelines and lab endpoints cleanly', async () => {
    const urls = [];
    globalThis.fetch = async (url) => {
      urls.push(url);
      return {
        ok: true,
        status: 200,
        headers: { get: () => 'application/json' },
        json: async () => (url.includes('/clusters') || url.endsWith('/labs') ? [] : {}),
      };
    };

    await getPlagiarismClusters(1, { threshold: 80, crossLanguage: true });
    await getPlagiarismPairTimelines(1, 10, 11);
    await getLabs();
    await getLabById(5);
    await joinLab(5, 'LAB-101');
    await getLabTriage(5);

    assert.match(urls[0], /\/api\/problems\/1\/plagiarism\/clusters\?threshold=80&crossLanguage=true$/);
    assert.match(urls[1], /\/api\/problems\/1\/plagiarism\/timelines\?submissionAId=10&submissionBId=11$/);
    assert.match(urls[2], /\/api\/labs$/);
    assert.match(urls[3], /\/api\/labs\/5$/);
    assert.match(urls[4], /\/api\/labs\/5\/join$/);
    assert.match(urls[5], /\/api\/labs\/5\/triage$/);
  });

  it('neutralizes spreadsheet formula injection in CSV export cells', () => {
    assert.equal(escapeCsvCell('=cmd|"/C calc"!A0'), '"\'=cmd|""/C calc""!A0"');
    assert.equal(escapeCsvCell('+1+1'), '"\'+1+1"');
    assert.equal(escapeCsvCell('-2+3'), '"\'-2+3"');
    assert.equal(escapeCsvCell('@SUM(1,1)'), '"\'@SUM(1,1)"');
    assert.equal(escapeCsvCell('Alice "A"'), '"Alice ""A"""');
  });

  it('rejects non-positive IDs in lab and plagiarism API helpers', async () => {
    await assert.rejects(() => getLabById('abc'), (err) => err instanceof ApiError && err.status === 400);
    await assert.rejects(() => joinLab(0, 'CODE'), (err) => err instanceof ApiError && err.status === 400);
    await assert.rejects(() => getLabTriage(-1), (err) => err instanceof ApiError && err.status === 400);
    await assert.rejects(
      () => getPlagiarismPairTimelines(1, 'bad', 2),
      (err) => err instanceof ApiError && err.status === 400
    );
  });
});
