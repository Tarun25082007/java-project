const API_BASE_URL = (
  import.meta.env?.VITE_API_BASE_URL || 'http://localhost:8080'
).replace(/\/+$/, '');

const ALLOWED_LANGUAGES = new Set(['JAVA', 'C']);
const ALLOWED_VERDICTS = new Set([
  'PENDING',
  'ACCEPTED',
  'WRONG_ANSWER',
  'COMPILATION_ERROR',
  'TIME_LIMIT_EXCEEDED',
  'RUNTIME_ERROR',
]);

export class ApiError extends Error {
  constructor(message, { status = 0, isNetworkError = false, details = null } = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.isNetworkError = isNetworkError;
    this.details = details;
  }
}

function isPlainObject(value) {
  return Boolean(value) && typeof value === 'object' && !Array.isArray(value);
}

function validateProblemSummary(item) {
  if (
    !isPlainObject(item) ||
    item.id == null ||
    typeof item.title !== 'string' ||
    typeof item.difficulty !== 'string' ||
    typeof item.timeLimitMs !== 'number' ||
    typeof item.memoryLimitMb !== 'number'
  ) {
    throw new ApiError('Invalid ProblemSummaryResponse payload from server.', {
      status: 502,
    });
  }
  return item;
}

function validateProblemDetail(data) {
  validateProblemSummary(data);
  if (typeof data.description !== 'string' || !Array.isArray(data.sampleTestCases)) {
    throw new ApiError('Invalid ProblemDetailResponse payload from server.', {
      status: 502,
    });
  }
  for (const sample of data.sampleTestCases) {
    if (
      !isPlainObject(sample) ||
      typeof sample.input !== 'string' ||
      typeof sample.expectedOutput !== 'string'
    ) {
      throw new ApiError('Invalid TestCaseSampleResponse item from server.', {
        status: 502,
      });
    }
  }
  return data;
}

function validateSubmissionCreated(data) {
  if (
    !isPlainObject(data) ||
    data.id == null ||
    data.problemId == null ||
    typeof data.studentName !== 'string' ||
    typeof data.language !== 'string' ||
    !ALLOWED_VERDICTS.has(String(data.verdict).toUpperCase())
  ) {
    throw new ApiError('Invalid SubmissionCreatedResponse payload from server.', {
      status: 502,
    });
  }
  return data;
}

function validateSubmissionResult(data) {
  validateSubmissionCreated(data);
  const testCaseResults = Array.isArray(data.testCaseResults)
    ? data.testCaseResults
    : [];

  for (const tc of testCaseResults) {
    if (
      !isPlainObject(tc) ||
      typeof tc.passed !== 'boolean' ||
      typeof tc.verdict !== 'string'
    ) {
      throw new ApiError('Invalid TestCaseResultResponse item from server.', {
        status: 502,
      });
    }
  }

  return {
    ...data,
    compileOutput: typeof data.compileOutput === 'string' ? data.compileOutput : '',
    testCaseResults,
  };
}

function validatePlagiarismPair(item) {
  if (
    !isPlainObject(item) ||
    item.submissionAId == null ||
    item.submissionBId == null ||
    typeof item.studentA !== 'string' ||
    typeof item.studentB !== 'string' ||
    typeof item.similarityPercent !== 'number'
  ) {
    throw new ApiError('Invalid PlagiarismPairResponse payload from server.', {
      status: 502,
    });
  }
  return item;
}

async function requestJson(path, options = {}) {
  const { headers = {}, body, signal, method = 'GET' } = options;
  const url = `${API_BASE_URL}${path}`;

  let response;
  try {
    response = await fetch(url, {
      method,
      signal,
      headers: {
        Accept: 'application/json',
        ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
        ...headers,
      },
      ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
    });
  } catch (err) {
    if (err?.name === 'AbortError') {
      throw err;
    }
    throw new ApiError(
      `Unable to reach CodeJudge backend at ${API_BASE_URL}. Ensure the Spring Boot server is running.`,
      { isNetworkError: true }
    );
  }

  const contentType = response.headers.get('content-type') || '';
  const isJson = contentType.includes('application/json');

  let payload = null;
  if (response.status !== 204) {
    try {
      payload = isJson ? await response.json() : await response.text();
    } catch {
      payload = null;
    }
  }

  if (!response.ok) {
    const serverMessage =
      isPlainObject(payload) && typeof payload.message === 'string' && payload.message
        ? payload.message
        : `Request failed with status ${response.status}`;
    throw new ApiError(serverMessage, {
      status: response.status,
      details: payload,
    });
  }

  return payload;
}

export async function getProblems({ signal } = {}) {
  const data = await requestJson('/api/problems', { signal });
  if (!Array.isArray(data)) {
    throw new ApiError('Invalid problems list response from server.', {
      status: 502,
    });
  }
  return data.map(validateProblemSummary);
}

export async function getProblemById(id, { signal } = {}) {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError('Invalid problem ID.', { status: 400 });
  }
  const data = await requestJson(`/api/problems/${numericId}`, { signal });
  return validateProblemDetail(data);
}

export async function createSubmission(submissionRequest, { signal } = {}) {
  if (!isPlainObject(submissionRequest)) {
    throw new ApiError('Submission payload is required.', { status: 400 });
  }

  const problemId = Number(submissionRequest.problemId);
  const studentName = String(submissionRequest.studentName || '').trim();
  const language = String(submissionRequest.language || '').trim().toUpperCase();
  const sourceCode = String(submissionRequest.sourceCode || '');

  if (!Number.isInteger(problemId) || problemId <= 0) {
    throw new ApiError('Valid problemId is required.', { status: 400 });
  }
  if (!studentName) {
    throw new ApiError('Student name is required.', { status: 400 });
  }
  if (!ALLOWED_LANGUAGES.has(language)) {
    throw new ApiError('Language must be JAVA or C.', { status: 400 });
  }
  if (!sourceCode.trim()) {
    throw new ApiError('Source code cannot be empty.', { status: 400 });
  }

  const data = await requestJson('/api/submissions', {
    method: 'POST',
    body: { problemId, studentName, language, sourceCode },
    signal,
  });
  return validateSubmissionCreated(data);
}

export async function getSubmissionResult(id, { signal } = {}) {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError('Invalid submission ID.', { status: 400 });
  }
  const data = await requestJson(`/api/submissions/${numericId}`, { signal });
  return validateSubmissionResult(data);
}

export async function getSubmissions({ problemId, signal } = {}) {
  let query = '';
  if (problemId !== undefined && problemId !== null && problemId !== '') {
    const numericId = Number(problemId);
    if (!Number.isInteger(numericId) || numericId <= 0) {
      throw new ApiError('Invalid problem ID for submissions.', { status: 400 });
    }
    query = `?problemId=${numericId}`;
  }
  const data = await requestJson(`/api/submissions${query}`, { signal });
  if (!Array.isArray(data)) {
    throw new ApiError('Invalid submissions list response from server.', {
      status: 502,
    });
  }
  return data.map(validateSubmissionResult);
}

export async function getPlagiarismReport(problemId, { signal } = {}) {
  const numericId = Number(problemId);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError('Invalid problem ID for plagiarism report.', {
      status: 400,
    });
  }
  const data = await requestJson(`/api/problems/${numericId}/plagiarism`, {
    signal,
  });
  if (!Array.isArray(data)) {
    throw new ApiError('Invalid plagiarism report response from server.', {
      status: 502,
    });
  }
  return data.map(validatePlagiarismPair);
}

export { API_BASE_URL };
