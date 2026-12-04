import assert from 'node:assert/strict';
import test from 'node:test';
import {
  ApiError,
  authApi,
  configureApiAuth,
  createSubmission,
  getLabById,
  getPlagiarismReport,
  getProblemById,
  getProblems,
  getSubmissionResult,
  runCode,
  streamSubmissionResult,
  updateProblem,
} from '../src/services/api.js';

function jsonResponse(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'content-type': 'application/json' },
  });
}

test('getProblems and getProblemById reject malformed payloads with ApiError 502', async () => {
  const originalFetch = globalThis.fetch;
  try {
    globalThis.fetch = async () => jsonResponse({ notAnArray: true });
    await assert.rejects(
      () => getProblems(),
      (err) => err instanceof ApiError && err.status === 502
    );

    globalThis.fetch = async () => jsonResponse([{ id: 1 }]);
    await assert.rejects(
      () => getProblems(),
      (err) => err instanceof ApiError && err.status === 502
    );

    globalThis.fetch = async () =>
      jsonResponse({
        id: 1,
        title: 'Two Sum',
        difficulty: 'EASY',
        timeLimitMs: 2000,
        memoryLimitMb: 256,
        description: 123,
        sampleTestCases: [],
      });
    await assert.rejects(
      () => getProblemById(1),
      (err) => err instanceof ApiError && err.status === 502
    );
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test('createSubmission, runCode, getSubmissionResult, and getPlagiarismReport validate payloads', async () => {
  const originalFetch = globalThis.fetch;
  try {
    await assert.rejects(
      () => createSubmission({ problemId: 1, language: 'RUST', sourceCode: 'fn main(){}' }),
      (err) => err instanceof ApiError && err.status === 400
    );

    await assert.rejects(
      () => createSubmission({ problemId: 1, language: 'JAVA', sourceCode: 'class Main{}', labId: -5 }),
      (err) => err instanceof ApiError && err.status === 400
    );

    globalThis.fetch = async () => jsonResponse({ id: 1, problemId: 1, verdict: 'INVALID_VERDICT' });
    await assert.rejects(
      () => createSubmission({ problemId: 1, language: 'JAVA', sourceCode: 'class Main{}' }),
      (err) => err instanceof ApiError && err.status === 502
    );

    globalThis.fetch = async () => jsonResponse({ language: 'JAVA', verdict: 'BAD' });
    await assert.rejects(
      () => runCode({ problemId: 1, language: 'JAVA', sourceCode: 'class Main{}' }),
      (err) => err instanceof ApiError && err.status === 502
    );

    globalThis.fetch = async () => jsonResponse({ id: 10 });
    await assert.rejects(
      () => getSubmissionResult(10),
      (err) => err instanceof ApiError && err.status === 502
    );

    globalThis.fetch = async () => jsonResponse([{ submissionAId: 1 }]);
    await assert.rejects(
      () => getPlagiarismReport(1),
      (err) => err instanceof ApiError && err.status === 502
    );
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test('requestJson formats payload.fields validation errors into ApiError message', async () => {
  const originalFetch = globalThis.fetch;
  try {
    globalThis.fetch = async () =>
      jsonResponse(
        {
          message: 'One or more fields failed validation',
          fields: { title: 'must not be blank', memoryLimitMb: 'must be >= 32' },
        },
        400
      );

    await assert.rejects(
      () => getProblems(),
      (err) =>
        err instanceof ApiError &&
        err.status === 400 &&
        err.message.includes('title: must not be blank') &&
        err.message.includes('memoryLimitMb: must be >= 32')
    );
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test('concurrent authApi.refresh() calls deduplicate into a single fetch call', async () => {
  const originalFetch = globalThis.fetch;
  let fetchCount = 0;
  try {
    globalThis.fetch = async () => {
      fetchCount += 1;
      await new Promise((r) => setTimeout(r, 15));
      return jsonResponse({ accessToken: 'tok-1', user: { id: 1, role: 'STUDENT' } });
    };

    const [a, b, c] = await Promise.all([authApi.refresh(), authApi.refresh(), authApi.refresh()]);
    assert.equal(fetchCount, 1);
    assert.equal(a.accessToken, 'tok-1');
    assert.equal(b.accessToken, 'tok-1');
    assert.equal(c.accessToken, 'tok-1');
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test('aborted 401 refresh does not trigger onAuthFailure', async () => {
  const originalFetch = globalThis.fetch;
  let authFailures = 0;
  try {
    configureApiAuth({
      getAccessToken: () => 'expired',
      onRefreshToken: async () => {
        const abortErr = new Error('The operation was aborted.');
        abortErr.name = 'AbortError';
        throw abortErr;
      },
      onAuthFailure: () => {
        authFailures += 1;
      },
    });

    globalThis.fetch = async () => jsonResponse({ error: 'Unauthorized' }, 401);

    await assert.rejects(
      () => getProblems(),
      (err) => err?.name === 'AbortError'
    );
    assert.equal(authFailures, 0);
  } finally {
    configureApiAuth({
      getAccessToken: () => null,
      onRefreshToken: null,
      onAuthFailure: null,
    });
    globalThis.fetch = originalFetch;
  }
});

test('requirePositiveId rejects 0, -1, and non-numeric IDs across endpoints', async () => {
  for (const badId of [0, -1, 'abc']) {
    await assert.rejects(
      () => getLabById(badId),
      (err) => err instanceof ApiError && err.status === 400
    );
    await assert.rejects(
      () => updateProblem(badId, {}),
      (err) => err instanceof ApiError && err.status === 400
    );
    assert.throws(
      () => streamSubmissionResult(badId),
      (err) => err instanceof ApiError && err.status === 400
    );
  }
});
