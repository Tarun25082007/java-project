import { AlertTriangle, ArrowRight, Clock, RefreshCw, Search } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import VerdictBadge from '../components/VerdictBadge';
import VerdictPanel from '../components/VerdictPanel';
import {
  loadSessionSubmissions,
  MOCK_SUBMISSIONS,
} from '../data/mockSubmissions';
import { getSubmissionResult, getSubmissions } from '../services/api';

export default function Submissions() {
  const [sessionSubmissions] = useState(() => loadSessionSubmissions());
  const [liveSubmissions, setLiveSubmissions] = useState([]);
  const [loadingList, setLoadingList] = useState(true);
  const [usingMockFallback, setUsingMockFallback] = useState(false);
  const [listError, setListError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);

  const [lookupId, setLookupId] = useState('');
  const [selectedSubmission, setSelectedSubmission] = useState(null);
  const [selectedIsMock, setSelectedIsMock] = useState(false);

  const [loadingLookup, setLoadingLookup] = useState(false);
  const [lookupError, setLookupError] = useState(null);

  useEffect(() => {
    const controller = new AbortController();

    getSubmissions({ signal: controller.signal })
      .then((list) => {
        if (controller.signal.aborted) return;
        setLiveSubmissions(list);
        setUsingMockFallback(false);
        setListError(null);
        setSelectedSubmission((prev) => prev || list[0] || sessionSubmissions[0] || null);
        setSelectedIsMock(false);
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;
        if (err?.isNetworkError) {
          setUsingMockFallback(true);
          setListError(null);
          setSelectedSubmission(
            (prev) => prev || sessionSubmissions[0] || MOCK_SUBMISSIONS[0] || null
          );
          setSelectedIsMock(sessionSubmissions.length === 0);
        } else {
          setListError(err?.message || 'Failed to load submission history.');
          setUsingMockFallback(false);
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoadingList(false);
        }
      });

    return () => controller.abort();
  }, [reloadTick, sessionSubmissions]);

  const handleRefreshList = () => {
    setLoadingList(true);
    setListError(null);
    setReloadTick((prev) => prev + 1);
  };

  const handleLookupSubmit = async (event) => {
    event.preventDefault();
    const trimmed = lookupId.trim();
    if (!trimmed) return;

    setLoadingLookup(true);
    setLookupError(null);

    try {
      const result = await getSubmissionResult(trimmed);
      setSelectedSubmission(result);
      setSelectedIsMock(false);
    } catch (err) {
      if (err?.isNetworkError) {
        const mockMatch = MOCK_SUBMISSIONS.find(
          (item) => String(item.id) === trimmed
        );
        if (mockMatch) {
          setSelectedSubmission(mockMatch);
          setSelectedIsMock(true);
        } else {
          setLookupError(
            `${err.message} (Mock IDs available offline: ${MOCK_SUBMISSIONS.map((m) => m.id).join(', ')})`
          );
        }
      } else {
        setLookupError(err?.message || `Submission #${trimmed} not found.`);
      }
    } finally {
      setLoadingLookup(false);
    }
  };

  const handleSelectItem = (item, isMock) => {
    setLookupError(null);
    setSelectedSubmission(item);
    setSelectedIsMock(isMock);
  };

  const handleRefreshSelected = async () => {
    if (!selectedSubmission?.id || selectedIsMock) return;
    setLoadingLookup(true);
    setLookupError(null);
    try {
      const updated = await getSubmissionResult(selectedSubmission.id);
      setSelectedSubmission(updated);
      setSelectedIsMock(false);
      setLiveSubmissions((prev) =>
        prev.map((item) => (item.id === updated.id ? updated : item))
      );
    } catch (err) {
      setLookupError(err?.message || `Failed to refresh submission #${selectedSubmission.id}.`);
    } finally {
      setLoadingLookup(false);
    }
  };

  const displayedLiveOrSession =
    liveSubmissions.length > 0 ? liveSubmissions : sessionSubmissions;

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">
            Submission Results
          </h2>
          <p className="text-sm text-text-secondary">
            Inspect live submission history via <code className="font-mono text-xs text-accent">GET /api/submissions</code> or look up a specific ID.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefreshList}
          disabled={loadingList}
          className="inline-flex items-center gap-2 self-start rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover disabled:opacity-50 sm:self-auto"
        >
          <RefreshCw
            className={`h-3.5 w-3.5 ${loadingList ? 'animate-spin' : ''}`}
            aria-hidden="true"
          />
          Refresh History
        </button>
      </div>

      {usingMockFallback ? (
        <div
          role="status"
          className="flex flex-wrap items-center justify-between gap-2 rounded-xl border border-warning/30 bg-warning-muted/40 px-4 py-3 text-xs"
        >
          <div className="flex items-center gap-2.5">
            <AlertTriangle className="h-4 w-4 shrink-0 text-warning" aria-hidden="true" />
            <p className="text-text-primary">
              <strong className="text-warning">Offline Fallback:</strong> Backend API is unreachable. Showing session cache and sample mock submissions.
            </p>
          </div>
          <button
            type="button"
            onClick={handleRefreshList}
            className="inline-flex items-center gap-1.5 rounded-lg border border-warning/40 bg-card px-3 py-1.5 font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className="h-3 w-3" aria-hidden="true" />
            Retry Live API
          </button>
        </div>
      ) : null}

      <form
        onSubmit={handleLookupSubmit}
        className="flex flex-col gap-3 rounded-xl border border-border-subtle bg-card p-4 sm:flex-row sm:items-center"
      >
        <div className="relative flex-1 sm:max-w-xs">
          <Search
            className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted"
            aria-hidden="true"
          />
          <input
            type="number"
            min="1"
            value={lookupId}
            onChange={(e) => setLookupId(e.target.value)}
            placeholder="Lookup submission ID (e.g. 42)"
            aria-label="Lookup submission by ID"
            className="w-full rounded-lg border border-border-subtle bg-surface py-2 pr-3 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
          />
        </div>
        <button
          type="submit"
          disabled={loadingLookup || !lookupId.trim()}
          className="inline-flex items-center justify-center rounded-lg bg-accent px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-50"
        >
          {loadingLookup ? 'Fetching...' : 'Fetch Result'}
        </button>
      </form>

      <div className="grid grid-cols-1 gap-5 lg:grid-cols-12">
        <div className="space-y-4 lg:col-span-5">
          {loadingList ? (
            <LoadingSkeleton rows={4} label="Loading submission history" />
          ) : listError ? (
            <ErrorState
              title="Unable to load submission history"
              message={listError}
              onRetry={handleRefreshList}
            />
          ) : displayedLiveOrSession.length > 0 ? (
            <Card>
              <CardHeader>
                <CardTitle>
                  {liveSubmissions.length > 0
                    ? `Recent Submissions (${liveSubmissions.length})`
                    : `This Session (${sessionSubmissions.length})`}
                </CardTitle>
              </CardHeader>
              <CardBody className="divide-y divide-border-subtle p-0">
                {displayedLiveOrSession.map((item) => {
                  const active =
                    selectedSubmission?.id === item.id && !selectedIsMock;
                  return (
                    <button
                      key={`sub-${item.id}`}
                      type="button"
                      onClick={() => handleSelectItem(item, false)}
                      className={`flex w-full items-center justify-between gap-3 px-4 py-3 text-left transition-colors ${
                        active ? 'bg-accent-muted/40' : 'hover:bg-card-hover/60'
                      }`}
                    >
                      <div className="min-w-0">
                        <p className="font-mono text-xs font-semibold text-text-primary">
                          Submission #{item.id} · Problem #{item.problemId}
                        </p>
                        <p className="mt-0.5 flex items-center gap-2 text-xs text-text-secondary">
                          <span>{item.studentName}</span>
                          <span>·</span>
                          <span>{item.language}</span>
                          {item.executionTimeMs != null ? (
                            <span className="inline-flex items-center gap-1 tabular-nums">
                              <Clock className="h-3 w-3" aria-hidden="true" />
                              {item.executionTimeMs}ms
                            </span>
                          ) : null}
                        </p>
                      </div>
                      <VerdictBadge verdict={item.verdict} />
                    </button>
                  );
                })}
              </CardBody>
            </Card>
          ) : !usingMockFallback ? (
            <EmptyState
              title="No submissions yet"
              description="Submit a solution from a problem workspace to see verdicts here."
            />
          ) : null}

          {usingMockFallback ? (
            <Card>
              <CardHeader>
                <CardTitle>Sample Mock Submissions</CardTitle>
                <span className="rounded bg-warning-muted px-2 py-0.5 text-[10px] font-semibold uppercase text-warning">
                  Mock Data
                </span>
              </CardHeader>
              <CardBody className="divide-y divide-border-subtle p-0">
                {MOCK_SUBMISSIONS.map((item) => {
                  const active =
                    selectedSubmission?.id === item.id && selectedIsMock;
                  return (
                    <button
                      key={`mock-${item.id}`}
                      type="button"
                      onClick={() => handleSelectItem(item, true)}
                      className={`flex w-full items-center justify-between gap-3 px-4 py-3 text-left transition-colors ${
                        active ? 'bg-accent-muted/40' : 'hover:bg-card-hover/60'
                      }`}
                    >
                      <div className="min-w-0">
                        <p className="font-mono text-xs font-semibold text-text-primary">
                          Submission #{item.id} · Problem #{item.problemId}
                        </p>
                        <p className="mt-0.5 flex items-center gap-2 text-xs text-text-secondary">
                          <span>{item.studentName}</span>
                          <span>·</span>
                          <span>{item.language}</span>
                          {item.executionTimeMs != null ? (
                            <span className="inline-flex items-center gap-1 tabular-nums">
                              <Clock className="h-3 w-3" aria-hidden="true" />
                              {item.executionTimeMs}ms
                            </span>
                          ) : null}
                        </p>
                      </div>
                      <VerdictBadge verdict={item.verdict} />
                    </button>
                  );
                })}
              </CardBody>
            </Card>
          ) : null}
        </div>

        <div className="lg:col-span-7">
          <Card>
            <CardHeader>
              <CardTitle>
                {selectedSubmission
                  ? `Submission #${selectedSubmission.id} Details`
                  : 'Submission Details'}
              </CardTitle>
              <div className="flex items-center gap-3">
                {selectedSubmission && !selectedIsMock ? (
                  <button
                    type="button"
                    onClick={handleRefreshSelected}
                    disabled={loadingLookup}
                    className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-surface px-2.5 py-1 text-xs font-medium text-text-primary hover:bg-card-hover disabled:opacity-50"
                  >
                    <RefreshCw
                      className={`h-3 w-3 ${loadingLookup ? 'animate-spin' : ''}`}
                      aria-hidden="true"
                    />
                    Refresh
                  </button>
                ) : null}
                {selectedSubmission?.problemId ? (
                  <Link
                    to={`/workspace/${selectedSubmission.problemId}`}
                    className="inline-flex items-center gap-1.5 text-xs font-medium text-accent hover:underline"
                  >
                    <span>Open Problem #{selectedSubmission.problemId}</span>
                    <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
                  </Link>
                ) : null}
              </div>
            </CardHeader>
            <CardBody>
              {loadingLookup ? (
                <LoadingSkeleton rows={4} label="Loading submission result" />
              ) : lookupError ? (
                <ErrorState title="Lookup failed" message={lookupError} />
              ) : selectedSubmission ? (
                <VerdictPanel
                  key={selectedSubmission.id}
                  submission={selectedSubmission}
                  isMockResponse={selectedIsMock}
                />
              ) : (
                <EmptyState
                  title="No submission selected"
                  description="Select a submission or fetch one by ID."
                />
              )}
            </CardBody>
          </Card>
        </div>
      </div>
    </div>
  );
}
