import { ArrowRight, Clock, Info, RefreshCw, Search } from 'lucide-react';
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import VerdictBadge from '../components/VerdictBadge';
import VerdictPanel from '../components/VerdictPanel';
import {
  loadSessionSubmissions,
  MOCK_SUBMISSIONS,
} from '../data/mockSubmissions';
import { getSubmissionResult } from '../services/api';

export default function Submissions() {
  const [sessionSubmissions] = useState(() => loadSessionSubmissions());
  const [lookupId, setLookupId] = useState('');
  const [selectedSubmission, setSelectedSubmission] = useState(
    () => sessionSubmissions[0] || MOCK_SUBMISSIONS[0] || null
  );
  const [selectedIsMock, setSelectedIsMock] = useState(
    () => sessionSubmissions.length === 0
  );

  const [loadingLookup, setLoadingLookup] = useState(false);
  const [lookupError, setLookupError] = useState(null);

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
    } catch (err) {
      setLookupError(err?.message || `Failed to refresh submission #${selectedSubmission.id}.`);
    } finally {
      setLoadingLookup(false);
    }
  };

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div>
        <h2 className="text-lg font-semibold text-text-primary">
          Submission Results
        </h2>
        <p className="text-sm text-text-secondary">
          Inspect live submission verdicts by ID via <code className="font-mono text-xs text-accent">GET /api/submissions/&#123;id&#125;</code> or review recent items.
        </p>
      </div>

      <div
        role="status"
        className="flex items-start gap-2.5 rounded-xl border border-accent/25 bg-accent-muted/30 px-4 py-3 text-xs text-text-secondary"
      >
        <Info className="mt-0.5 h-4 w-4 shrink-0 text-accent" aria-hidden="true" />
        <p>
          A global server-side submission history endpoint is pending backend integration.
          Submissions created in this browser session are cached locally, alongside sample mock records.
        </p>
      </div>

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
          {sessionSubmissions.length > 0 ? (
            <Card>
              <CardHeader>
                <CardTitle>This Session ({sessionSubmissions.length})</CardTitle>
              </CardHeader>
              <CardBody className="divide-y divide-border-subtle p-0">
                {sessionSubmissions.map((item) => {
                  const active =
                    selectedSubmission?.id === item.id && !selectedIsMock;
                  return (
                    <button
                      key={`session-${item.id}`}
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
                        <p className="mt-0.5 text-xs text-text-secondary">
                          {item.studentName} · {item.language}
                        </p>
                      </div>
                      <VerdictBadge verdict={item.verdict} />
                    </button>
                  );
                })}
              </CardBody>
            </Card>
          ) : null}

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
