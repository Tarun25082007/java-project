import { ChevronLeft, ChevronRight, Code2, RefreshCw, Search } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import { IntegrityBadge, TelemetrySummaryPanel } from '../components/IntegrityBadge';
import MonacoCodeEditor from '../components/MonacoCodeEditor';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import VerdictBadge from '../components/VerdictBadge';
import VerdictPanel from '../components/VerdictPanel';
import { useAuth } from '../context/authContextStore';
import { getSubmissionResult, getSubmissions } from '../services/api';
import { getLanguageConfig } from '../utils/codeTemplates';

const VERDICTS = [
  'ALL',
  'ACCEPTED',
  'WRONG_ANSWER',
  'COMPILATION_ERROR',
  'TIME_LIMIT_EXCEEDED',
  'RUNTIME_ERROR',
  'PENDING',
  'SUBMITTED',
  'SYSTEM_ERROR',
];
const LANGUAGES = ['ALL', 'JAVA', 'C', 'PYTHON'];

export default function Submissions() {
  const { isInstructor } = useAuth();
  const [pageData, setPageData] = useState({ content: [], page: 0, totalElements: 0, totalPages: 0 });
  const [loadingList, setLoadingList] = useState(true);
  const [listError, setListError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);

  const [verdictFilter, setVerdictFilter] = useState('ALL');
  const [languageFilter, setLanguageFilter] = useState('ALL');
  const [mineOnly, setMineOnly] = useState(false);
  const [page, setPage] = useState(0);

  const [lookupId, setLookupId] = useState('');
  const [selectedSubmission, setSelectedSubmission] = useState(null);
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [detailError, setDetailError] = useState(null);
  const detailAbortRef = useRef(null);

  useEffect(() => {
    const controller = new AbortController();
    getSubmissions({
      verdict: verdictFilter,
      language: languageFilter,
      mine: mineOnly,
      page,
      size: 15,
      signal: controller.signal,
    })
      .then((res) => {
        if (controller.signal.aborted) return;
        setPageData(res);
        setListError(null);
      })
      .catch((err) => {
        if (err?.name !== 'AbortError' && !controller.signal.aborted) {
          setListError(err?.message || 'Failed to load submissions.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoadingList(false);
      });
    return () => controller.abort();
  }, [verdictFilter, languageFilter, mineOnly, page, reloadTick]);

  useEffect(() => () => detailAbortRef.current?.abort(), []);

  const fetchList = () => {
    setLoadingList(true);
    setListError(null);
    setReloadTick((t) => t + 1);
  };

  const loadSubmissionDetail = async (id) => {
    detailAbortRef.current?.abort();
    const controller = new AbortController();
    detailAbortRef.current = controller;
    setLoadingDetail(true);
    setDetailError(null);
    try {
      const detail = await getSubmissionResult(id, { signal: controller.signal });
      if (!controller.signal.aborted) {
        setSelectedSubmission(detail);
      }
    } catch (err) {
      if (err?.name !== 'AbortError' && !controller.signal.aborted) {
        setDetailError(err?.message || `Failed to load submission #${id}.`);
      }
    } finally {
      if (!controller.signal.aborted) {
        setLoadingDetail(false);
      }
    }
  };

  const handleLookupSubmit = (e) => {
    e.preventDefault();
    const trimmed = lookupId.trim();
    if (trimmed) {
      loadSubmissionDetail(trimmed);
    }
  };

  const rows = pageData.content || [];

  return (
    <div className="mx-auto max-w-7xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">Submissions</h2>
          <p className="text-sm text-text-secondary">
            Filter submissions across problems, inspect test case verdicts, and view source code.
          </p>
        </div>

        <form onSubmit={handleLookupSubmit} className="flex items-center gap-2">
          <div className="relative">
            <Search className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
            <input
              type="number"
              min="1"
              value={lookupId}
              onChange={(e) => setLookupId(e.target.value)}
              placeholder="Submission ID..."
              className="h-9 w-40 rounded-lg border border-border-subtle bg-card pr-3 pl-8 text-xs text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
            />
          </div>
          <button
            type="submit"
            disabled={loadingDetail || !lookupId.trim()}
            className="h-9 rounded-lg bg-accent px-3 text-xs font-medium text-white hover:bg-accent-hover disabled:opacity-50"
          >
            Inspect
          </button>
          <button
            type="button"
            onClick={() => fetchList()}
            disabled={loadingList}
            aria-label="Refresh submissions"
            title="Refresh submissions"
            className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${loadingList ? 'animate-spin' : ''}`} aria-hidden="true" />
          </button>
        </form>
      </div>

      <div className="flex flex-wrap items-center gap-2.5 rounded-xl border border-border-subtle bg-card p-3">
        <select
          value={verdictFilter}
          onChange={(e) => {
            setVerdictFilter(e.target.value);
            setPage(0);
          }}
          aria-label="Filter by verdict"
          className="h-8 rounded-lg border border-border-subtle bg-canvas px-2.5 text-xs text-text-primary"
        >
          {VERDICTS.map((v) => (
            <option key={v} value={v}>
              Verdict: {v}
            </option>
          ))}
        </select>

        <select
          value={languageFilter}
          onChange={(e) => {
            setLanguageFilter(e.target.value);
            setPage(0);
          }}
          aria-label="Filter by language"
          className="h-8 rounded-lg border border-border-subtle bg-canvas px-2.5 text-xs text-text-primary"
        >
          {LANGUAGES.map((l) => (
            <option key={l} value={l}>
              Language: {l}
            </option>
          ))}
        </select>

        {isInstructor ? (
          <label className="inline-flex cursor-pointer items-center gap-2 rounded-lg border border-border-subtle bg-canvas px-3 py-1.5 text-xs text-text-secondary">
            <input
              type="checkbox"
              checked={mineOnly}
              onChange={(e) => {
                setMineOnly(e.target.checked);
                setPage(0);
              }}
              className="accent-accent"
            />
            <span>My Submissions Only</span>
          </label>
        ) : null}

        <span className="ml-auto font-mono text-xs text-text-muted tabular-nums">
          {pageData.totalElements ?? 0} total
        </span>
      </div>

      <div className="grid grid-cols-1 gap-5 lg:grid-cols-12">
        <Card className="lg:col-span-5">
          <CardHeader>
            <CardTitle>Submission History</CardTitle>
          </CardHeader>
          <CardBody className="space-y-3 p-3">
            {loadingList ? (
              <LoadingSkeleton lines={5} />
            ) : listError ? (
              <ErrorState title="Could not load submissions" message={listError} onRetry={() => fetchList()} />
            ) : rows.length === 0 ? (
              <EmptyState title="No submissions found" description="Try adjusting your filters or submit a solution." />
            ) : (
              <>
                <div className="space-y-2">
                  {rows.map((item) => {
                    const selected = selectedSubmission?.id === item.id;
                    return (
                      <button
                        key={item.id}
                        type="button"
                        onClick={() => loadSubmissionDetail(item.id)}
                        className={`w-full rounded-xl border p-3 text-left transition-colors ${
                          selected
                            ? 'border-accent bg-accent-muted/30'
                            : 'border-border-subtle bg-surface hover:bg-card-hover'
                        }`}
                      >
                        <div className="flex items-center justify-between gap-2">
                          <span className="truncate text-xs font-semibold text-text-primary">
                            {item.problemTitle || `Problem #${item.problemId}`}
                          </span>
                          <div className="flex items-center gap-1.5">
                            {item.integrityLevel && item.integrityLevel !== 'LOW' ? (
                              <IntegrityBadge
                                compact
                                level={item.integrityLevel}
                                score={item.integrityScore}
                              />
                            ) : null}
                            <VerdictBadge verdict={item.verdict} />
                          </div>
                        </div>
                        <div className="mt-1.5 flex flex-wrap items-center justify-between gap-2 text-[11px] text-text-secondary">
                          <span>
                            #{item.id} • {item.studentName} •{' '}
                            <span className="font-mono">{item.language}</span>
                          </span>
                          <span className="font-mono tabular-nums">
                            {item.totalCount ? `${item.passedCount ?? 0}/${item.totalCount} • ` : ''}
                            {item.executionTimeMs ?? 0} ms
                          </span>
                        </div>
                        {item.createdAt ? (
                          <p className="mt-1 text-[10px] text-text-muted">
                            {new Date(item.createdAt).toLocaleString()}
                          </p>
                        ) : null}
                      </button>
                    );
                  })}
                </div>

                {pageData.totalPages > 1 ? (
                  <div className="flex items-center justify-between border-t border-border-subtle pt-3 text-xs">
                    <button
                      type="button"
                      disabled={page <= 0}
                      onClick={() => setPage((p) => Math.max(0, p - 1))}
                      className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-card px-2.5 py-1 text-text-primary disabled:opacity-40"
                    >
                      <ChevronLeft className="h-3.5 w-3.5" />
                      Prev
                    </button>
                    <span className="font-mono text-text-secondary">
                      Page {page + 1} / {pageData.totalPages}
                    </span>
                    <button
                      type="button"
                      disabled={page + 1 >= pageData.totalPages}
                      onClick={() => setPage((p) => p + 1)}
                      className="inline-flex items-center gap-1 rounded-lg border border-border-subtle bg-card px-2.5 py-1 text-text-primary disabled:opacity-40"
                    >
                      Next
                      <ChevronRight className="h-3.5 w-3.5" />
                    </button>
                  </div>
                ) : null}
              </>
            )}
          </CardBody>
        </Card>

        <div className="space-y-4 lg:col-span-7">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <CardTitle>
                {selectedSubmission ? `Submission #${selectedSubmission.id}` : 'Submission Inspector'}
              </CardTitle>
              {selectedSubmission?.problemId ? (
                <Link
                  to={`/workspace/${selectedSubmission.problemId}`}
                  className="text-xs font-medium text-accent hover:underline"
                >
                  Open Problem
                </Link>
              ) : null}
            </CardHeader>
            <CardBody>
              {loadingDetail ? (
                <LoadingSkeleton lines={4} />
              ) : detailError ? (
                <ErrorState title="Lookup failed" message={detailError} />
              ) : !selectedSubmission && rows.length > 0 ? (
                <EmptyState
                  title="Select a submission"
                  description="Choose a submission from the list or enter a submission ID above to inspect its verdict and code."
                />
              ) : (
                <VerdictPanel
                  key={selectedSubmission?.id ?? 'none'}
                  mode="submit"
                  submission={selectedSubmission}
                />
              )}
            </CardBody>
          </Card>

          {selectedSubmission?.telemetry ? (
            <TelemetrySummaryPanel
              studentName={selectedSubmission.studentName}
              telemetry={selectedSubmission.telemetry}
            />
          ) : null}

          {selectedSubmission?.sourceCode ? (
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <CardTitle className="flex items-center gap-2">
                  <Code2 className="h-4 w-4 text-accent" />
                  Submitted Source Code ({selectedSubmission.language})
                </CardTitle>
              </CardHeader>
              <CardBody className="p-0">
                <div className="h-72">
                  <MonacoCodeEditor
                    readOnly
                    syncKey={selectedSubmission.id}
                    language={getLanguageConfig(selectedSubmission.language).monacoLanguage}
                    value={selectedSubmission.sourceCode}
                  />
                </div>
              </CardBody>
            </Card>
          ) : selectedSubmission ? (
            <div className="rounded-xl border border-border-subtle bg-surface p-4 text-xs text-text-secondary">
              Source code is restricted to the submission author and instructors.
            </div>
          ) : null}
        </div>
      </div>
    </div>
  );
}
