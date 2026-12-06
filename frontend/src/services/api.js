const API_BASE_URL = (
  import.meta.env?.VITE_API_BASE_URL ?? 'http://localhost:8080'
).replace(/\/+$/, '');

export const IS_DEMO_MODE = import.meta.env?.VITE_DEMO_MODE === 'true';

const ALLOWED_LANGUAGES = new Set(['JAVA', 'C', 'PYTHON']);
const ALLOWED_VERDICTS = new Set([
  'PENDING',
  'SUBMITTED',
  'ACCEPTED',
  'WRONG_ANSWER',
  'COMPILATION_ERROR',
  'TIME_LIMIT_EXCEEDED',
  'RUNTIME_ERROR',
  'SYSTEM_ERROR',
]);

let authHooks = {
  getAccessToken: () => null,
  onRefreshToken: null,
  onAuthFailure: null,
};

let activeRefreshPromise = null;
let inFlightRefreshRequest = null;

export function configureApiAuth(hooks) {
  authHooks = { ...authHooks, ...hooks };
}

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
    throw new ApiError('Invalid ProblemSummaryResponse payload from server.', { status: 502 });
  }
  return item;
}

function validateProblemDetail(data) {
  validateProblemSummary(data);
  if (typeof data.description !== 'string' || !Array.isArray(data.sampleTestCases)) {
    throw new ApiError('Invalid ProblemDetailResponse payload from server.', { status: 502 });
  }
  for (const sample of data.sampleTestCases) {
    if (
      !isPlainObject(sample) ||
      typeof sample.input !== 'string' ||
      typeof sample.expectedOutput !== 'string'
    ) {
      throw new ApiError('Invalid TestCaseSampleResponse item from server.', { status: 502 });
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
    throw new ApiError('Invalid SubmissionCreatedResponse payload from server.', { status: 502 });
  }
  return data;
}

function validateTestCaseResults(rawResults) {
  const testCaseResults = Array.isArray(rawResults) ? rawResults : [];
  for (const tc of testCaseResults) {
    if (!isPlainObject(tc) || typeof tc.passed !== 'boolean' || typeof tc.verdict !== 'string') {
      throw new ApiError('Invalid TestCaseResultResponse item from server.', { status: 502 });
    }
  }
  return testCaseResults;
}

function validateSubmissionResult(data) {
  validateSubmissionCreated(data);
  const testCaseResults = validateTestCaseResults(data.testCaseResults);
  return {
    ...data,
    compileOutput: typeof data.compileOutput === 'string' ? data.compileOutput : '',
    testCaseResults,
  };
}

function validateRunCodeResponse(data) {
  if (
    !isPlainObject(data) ||
    typeof data.language !== 'string' ||
    !ALLOWED_VERDICTS.has(String(data.verdict).toUpperCase())
  ) {
    throw new ApiError('Invalid RunCodeResponse payload from server.', { status: 502 });
  }
  const testCaseResults = validateTestCaseResults(data.testCaseResults);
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
    throw new ApiError('Invalid PlagiarismPairResponse payload from server.', { status: 502 });
  }
  return item;
}

async function tryRefreshAccessToken() {
  if (!authHooks.onRefreshToken) return null;
  if (!activeRefreshPromise) {
    activeRefreshPromise = Promise.resolve()
      .then(() => authHooks.onRefreshToken())
      .finally(() => {
        activeRefreshPromise = null;
      });
  }
  return activeRefreshPromise;
}

async function requestJson(path, options = {}, retried = false) {
  const { headers = {}, body, signal, method = 'GET', skipAuthRefresh = false, keepalive = false } = options;
  const url = `${API_BASE_URL}${path}`;
  const token = authHooks.getAccessToken?.();

  let response;
  try {
    response = await fetch(url, {
      method,
      signal,
      keepalive,
      credentials: 'include',
      headers: {
        Accept: 'application/json',
        ...(body !== undefined ? { 'Content-Type': 'application/json' } : {}),
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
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

  if (response.status === 401 && !retried && !skipAuthRefresh) {
    try {
      const nextToken = await tryRefreshAccessToken();
      if (nextToken) {
        return requestJson(
          path,
          { ...options, headers: { ...headers, Authorization: `Bearer ${nextToken}` } },
          true
        );
      }
      authHooks.onAuthFailure?.();
    } catch (refreshErr) {
      if (refreshErr?.name === 'AbortError' || signal?.aborted) {
        throw refreshErr;
      }
      authHooks.onAuthFailure?.();
    }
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
    let serverMessage =
      isPlainObject(payload) && typeof payload.message === 'string' && payload.message
        ? payload.message
        : `Request failed with status ${response.status}`;
    if (isPlainObject(payload?.fields)) {
      const fieldMessages = Object.entries(payload.fields)
        .map(([field, msg]) => `${field}: ${msg}`)
        .join('; ');
      if (fieldMessages) {
        serverMessage = `${serverMessage} (${fieldMessages})`;
      }
    }
    throw new ApiError(serverMessage, {
      status: response.status,
      details: payload,
    });
  }

  return payload;
}

export const authApi = {
  register: (payload) =>
    requestJson('/api/auth/register', { method: 'POST', body: payload, skipAuthRefresh: true }),
  login: (payload) =>
    requestJson('/api/auth/login', { method: 'POST', body: payload, skipAuthRefresh: true }),
  googleLogin: (payload) =>
    requestJson('/api/auth/google', { method: 'POST', body: payload, skipAuthRefresh: true }),
  refresh: () => {
    if (!inFlightRefreshRequest) {
      inFlightRefreshRequest = requestJson('/api/auth/refresh', {
        method: 'POST',
        skipAuthRefresh: true,
      }).finally(() => {
        inFlightRefreshRequest = null;
      });
    }
    return inFlightRefreshRequest;
  },
  logout: () =>
    requestJson('/api/auth/logout', { method: 'POST', skipAuthRefresh: true, keepalive: true }),
  me: () => requestJson('/api/auth/me'),
};

export async function getProblems({ search, difficulty, tag, signal } = {}) {
  const params = new URLSearchParams();
  if (search) params.set('search', search);
  if (difficulty && difficulty !== 'ALL') params.set('difficulty', difficulty);
  if (tag && tag !== 'ALL') params.set('tag', tag);
  const qs = params.toString();
  const data = await requestJson(`/api/problems${qs ? `?${qs}` : ''}`, { signal });
  if (!Array.isArray(data)) {
    throw new ApiError('Invalid problems list response from server.', { status: 502 });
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

export async function getAdminProblemById(id, { signal } = {}) {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError('Invalid problem ID.', { status: 400 });
  }
  return requestJson(`/api/admin/problems/${numericId}`, { signal });
}

export async function createProblem(payload, { signal } = {}) {
  return requestJson('/api/problems', { method: 'POST', body: payload, signal });
}

function requirePositiveId(id, label = 'ID') {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError(`Invalid ${label}.`, { status: 400 });
  }
  return numericId;
}

export async function updateProblem(id, payload, { signal } = {}) {
  const numericId = requirePositiveId(id, 'problem ID');
  return requestJson(`/api/problems/${numericId}`, { method: 'PUT', body: payload, signal });
}

export async function deleteProblem(id, { signal } = {}) {
  const numericId = requirePositiveId(id, 'problem ID');
  return requestJson(`/api/problems/${numericId}`, { method: 'DELETE', signal });
}

export async function getAnalyticsOverview({ signal } = {}) {
  return requestJson('/api/admin/analytics', { signal });
}

export async function getJudgeMetrics({ signal } = {}) {
  return requestJson('/api/judge/metrics', { signal });
}

export async function getLeaderboard({ signal } = {}) {
  return requestJson('/api/leaderboard', { signal });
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
  if (!ALLOWED_LANGUAGES.has(language)) {
    throw new ApiError('Language must be JAVA, C, or PYTHON.', { status: 400 });
  }
  if (!sourceCode.trim()) {
    throw new ApiError('Source code cannot be empty.', { status: 400 });
  }

  const hasLabId =
    submissionRequest.labId !== undefined &&
    submissionRequest.labId !== null &&
    submissionRequest.labId !== '';
  const labId = hasLabId ? requirePositiveId(submissionRequest.labId, 'lab ID') : null;

  const body = {
    problemId,
    language,
    sourceCode,
    ...(studentName ? { studentName } : {}),
    ...(labId !== null ? { labId } : {}),
    ...(isPlainObject(submissionRequest.telemetry)
      ? { telemetry: submissionRequest.telemetry }
      : {}),
  };

  const data = await requestJson('/api/submissions', {
    method: 'POST',
    body,
    signal,
  });
  return validateSubmissionCreated(data);
}

export async function runCode(runRequest, { signal } = {}) {
  if (!isPlainObject(runRequest)) {
    throw new ApiError('Run payload is required.', { status: 400 });
  }

  const hasCustomInput = runRequest.customInput !== undefined && runRequest.customInput !== null;
  const problemId =
    runRequest.problemId !== undefined && runRequest.problemId !== null && runRequest.problemId !== ''
      ? Number(runRequest.problemId)
      : null;
  const language = String(runRequest.language || '').trim().toUpperCase();
  const sourceCode = String(runRequest.sourceCode || '');

  if (problemId !== null && (!Number.isInteger(problemId) || problemId <= 0)) {
    throw new ApiError('Valid problemId is required.', { status: 400 });
  }
  if (problemId === null && !hasCustomInput) {
    throw new ApiError('Either problemId or customInput is required.', { status: 400 });
  }
  if (!ALLOWED_LANGUAGES.has(language)) {
    throw new ApiError('Language must be JAVA, C, or PYTHON.', { status: 400 });
  }
  if (!sourceCode.trim()) {
    throw new ApiError('Source code cannot be empty.', { status: 400 });
  }

  const body = {
    ...(problemId !== null ? { problemId } : {}),
    language,
    sourceCode,
    ...(hasCustomInput ? { customInput: String(runRequest.customInput) } : {}),
  };

  const data = await requestJson('/api/submissions/run', {
    method: 'POST',
    body,
    signal,
  });
  return validateRunCodeResponse(data);
}

export async function getSubmissionResult(id, { signal } = {}) {
  const numericId = Number(id);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError('Invalid submission ID.', { status: 400 });
  }
  const data = await requestJson(`/api/submissions/${numericId}`, { signal });
  return validateSubmissionResult(data);
}

export async function getSubmissions({ problemId, verdict, language, mine, page = 0, size = 20, signal } = {}) {
  const params = new URLSearchParams();
  if (problemId !== undefined && problemId !== null && problemId !== '') {
    const numericId = Number(problemId);
    if (!Number.isInteger(numericId) || numericId <= 0) {
      throw new ApiError('Invalid problem ID for submissions.', { status: 400 });
    }
    params.set('problemId', String(numericId));
  }
  if (verdict && verdict !== 'ALL') params.set('verdict', verdict);
  if (language && language !== 'ALL') params.set('language', language);
  if (mine) params.set('mine', 'true');
  params.set('page', String(page));
  params.set('size', String(size));

  const data = await requestJson(`/api/submissions?${params.toString()}`, { signal });
  if (Array.isArray(data)) {
    return {
      content: data,
      page: 0,
      size: data.length,
      totalElements: data.length,
      totalPages: 1,
    };
  }
  if (!isPlainObject(data) || !Array.isArray(data.content)) {
    throw new ApiError('Invalid submissions list response from server.', { status: 502 });
  }
  return data;
}

export function streamSubmissionResult(id, { onUpdate, onError } = {}) {
  const numericId = requirePositiveId(id, 'submission ID');
  if (typeof EventSource === 'undefined') {
    return () => {};
  }
  const token = authHooks.getAccessToken?.();
  const qs = token ? `?token=${encodeURIComponent(token)}` : '';
  const source = new EventSource(`${API_BASE_URL}/api/submissions/${numericId}/stream${qs}`, {
    withCredentials: true,
  });

  source.addEventListener('VERDICT_UPDATE', (event) => {
    try {
      const parsed = JSON.parse(event.data);
      onUpdate?.(validateSubmissionResult(parsed));
    } catch (err) {
      onError?.(err);
    }
  });

  source.onerror = (err) => {
    source.close();
    onError?.(err);
  };

  return () => source.close();
}

export async function getPlagiarismReport(problemId, { crossLanguage = false, signal } = {}) {
  const numericId = Number(problemId);
  if (!Number.isInteger(numericId) || numericId <= 0) {
    throw new ApiError('Invalid problem ID for plagiarism report.', { status: 400 });
  }
  const qs = crossLanguage ? '?crossLanguage=true' : '';
  const data = await requestJson(`/api/problems/${numericId}/plagiarism${qs}`, { signal });
  if (!Array.isArray(data)) {
    throw new ApiError('Invalid plagiarism report response from server.', { status: 502 });
  }
  return data.map(validatePlagiarismPair);
}

export async function getPlagiarismComparison(problemId, submissionAId, submissionBId, { signal } = {}) {
  const pid = requirePositiveId(problemId, 'problem ID');
  const aId = requirePositiveId(submissionAId, 'submissionAId');
  const bId = requirePositiveId(submissionBId, 'submissionBId');
  const params = new URLSearchParams({
    submissionAId: String(aId),
    submissionBId: String(bId),
  });
  return requestJson(`/api/problems/${pid}/plagiarism/compare?${params.toString()}`, { signal });
}

export async function getPlagiarismClusters(
  problemId,
  { threshold = 75, crossLanguage = false, signal } = {}
) {
  const numericId = requirePositiveId(problemId, 'problem ID for plagiarism clusters');
  const params = new URLSearchParams({
    threshold: String(threshold),
    crossLanguage: String(Boolean(crossLanguage)),
  });
  return requestJson(`/api/problems/${numericId}/plagiarism/clusters?${params.toString()}`, { signal });
}

export async function getPlagiarismPairTimelines(problemId, submissionAId, submissionBId, { signal } = {}) {
  const pid = requirePositiveId(problemId, 'problem ID');
  const aId = requirePositiveId(submissionAId, 'submissionAId');
  const bId = requirePositiveId(submissionBId, 'submissionBId');
  const params = new URLSearchParams({
    submissionAId: String(aId),
    submissionBId: String(bId),
  });
  return requestJson(`/api/problems/${pid}/plagiarism/timelines?${params.toString()}`, { signal });
}

export async function updatePlagiarismReview(problemId, payload, { signal } = {}) {
  const pid = requirePositiveId(problemId, 'problem ID');
  return requestJson(`/api/problems/${pid}/plagiarism/review`, {
    method: 'PUT',
    body: payload,
    signal,
  });
}

export async function getLabs({ signal } = {}) {
  return requestJson('/api/labs', { signal });
}

export async function getLabById(id, { signal } = {}) {
  const numericId = requirePositiveId(id, 'lab ID');
  return requestJson(`/api/labs/${numericId}`, { signal });
}

export async function joinLab(id, accessCode = '', { signal } = {}) {
  const numericId = requirePositiveId(id, 'lab ID');
  return requestJson(`/api/labs/${numericId}/join`, {
    method: 'POST',
    body: { accessCode },
    signal,
  });
}

export async function createLab(payload, { signal } = {}) {
  return requestJson('/api/labs', { method: 'POST', body: payload, signal });
}

export async function updateLab(id, payload, { signal } = {}) {
  const numericId = requirePositiveId(id, 'lab ID');
  return requestJson(`/api/labs/${numericId}`, { method: 'PUT', body: payload, signal });
}

export async function deleteLab(id, { signal } = {}) {
  const numericId = requirePositiveId(id, 'lab ID');
  return requestJson(`/api/labs/${numericId}`, { method: 'DELETE', signal });
}

export async function getLabTriage(id, { signal } = {}) {
  const numericId = requirePositiveId(id, 'lab ID');
  return requestJson(`/api/labs/${numericId}/triage`, { signal });
}

export { API_BASE_URL };
