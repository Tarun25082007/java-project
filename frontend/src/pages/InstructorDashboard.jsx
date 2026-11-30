import {
  AlertTriangle,
  ArrowRight,
  GitCompareArrows,
  Info,
  RefreshCw,
  ShieldAlert,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import DifficultyBadge from '../components/DifficultyBadge';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { MOCK_PLAGIARISM_BY_PROBLEM } from '../data/mockPlagiarism';
import { MOCK_PROBLEMS } from '../data/mockProblems';
import { getProblems } from '../services/api';

export default function InstructorDashboard() {
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [usingMockData, setUsingMockData] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  useEffect(() => {
    const controller = new AbortController();

    getProblems({ signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        setProblems(data);
        setError(null);
        setUsingMockData(false);
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;

        if (err?.isNetworkError) {
          setProblems(MOCK_PROBLEMS);
          setUsingMockData(true);
          setError(null);
        } else {
          setProblems([]);
          setUsingMockData(false);
          setError(err?.message || 'Failed to load problems from backend.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      });

    return () => controller.abort();
  }, [reloadTick]);

  const handleRetry = () => {
    setLoading(true);
    setError(null);
    setUsingMockData(false);
    setReloadTick((prev) => prev + 1);
  };

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">
            Instructor Integrity Hub
          </h2>
          <p className="text-sm text-text-secondary">
            Review automated similarity reports across submitted programming problems.
          </p>
        </div>

        <Link
          to="/instructor/plagiarism"
          className="inline-flex items-center gap-2 self-start rounded-lg bg-accent px-4 py-2 text-xs font-semibold text-white transition-colors hover:bg-accent-hover sm:self-auto"
        >
          <GitCompareArrows className="h-4 w-4" aria-hidden="true" />
          <span>Open Plagiarism Dashboard</span>
        </Link>
      </div>

      <div
        role="note"
        className="flex items-start gap-3 rounded-xl border border-accent/25 bg-accent-muted/30 p-4 text-xs text-text-secondary"
      >
        <Info className="mt-0.5 h-4 w-4 shrink-0 text-accent" aria-hidden="true" />
        <div className="space-y-1">
          <p className="font-semibold text-text-primary">
            Human Review Required — Not Automatic Proof
          </p>
          <p>
            Similarity percentages highlight structural or lexical overlap between submissions as indicators for instructor review, not definitive proof of plagiarism. Development role switching is active without authentication.
          </p>
        </div>
      </div>

      {usingMockData ? (
        <div
          role="status"
          className="flex flex-col gap-3 rounded-xl border border-warning/30 bg-warning-muted/40 px-4 py-3 text-xs text-text-primary sm:flex-row sm:items-center sm:justify-between"
        >
          <div className="flex items-center gap-2.5">
            <AlertTriangle className="h-4 w-4 shrink-0 text-warning" aria-hidden="true" />
            <span>
              <strong className="text-warning">Offline Mock Data:</strong> Backend API is unreachable. Showing sample problem catalog.
            </span>
          </div>
          <button
            type="button"
            onClick={handleRetry}
            className="inline-flex shrink-0 items-center gap-1.5 self-start rounded-lg border border-warning/40 bg-card px-3 py-1.5 font-medium text-text-primary hover:bg-card-hover sm:self-auto"
          >
            <RefreshCw className="h-3 w-3" aria-hidden="true" />
            Retry Live API
          </button>
        </div>
      ) : null}

      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <ShieldAlert className="h-4 w-4 text-accent" aria-hidden="true" />
            <span>Select a Problem to Inspect Plagiarism</span>
          </CardTitle>
        </CardHeader>
        <CardBody>
          {loading ? (
            <LoadingSkeleton rows={4} label="Loading problems for instructor review" />
          ) : error ? (
            <ErrorState
              title="Could not load problems"
              message={error}
              onRetry={handleRetry}
            />
          ) : problems.length === 0 ? (
            <EmptyState
              title="No problems found"
              description="No problems are available to inspect."
            />
          ) : (
            <div className="grid grid-cols-1 gap-3 md:grid-cols-2">
              {problems.map((problem) => {
                const samplePairs = MOCK_PLAGIARISM_BY_PROBLEM[problem.id] || [];
                const highCount = samplePairs.filter(
                  (p) => p.similarityPercent >= 75
                ).length;

                return (
                  <div
                    key={problem.id}
                    className="flex flex-col justify-between gap-3 rounded-xl border border-border-subtle bg-surface p-4 transition-colors hover:border-border-strong"
                  >
                    <div className="flex items-start justify-between gap-3">
                      <div className="min-w-0">
                        <span className="font-mono text-xs text-text-muted">
                          Problem #{problem.id}
                        </span>
                        <h3 className="mt-0.5 truncate text-sm font-semibold text-text-primary">
                          {problem.title}
                        </h3>
                      </div>
                      <DifficultyBadge difficulty={problem.difficulty} />
                    </div>

                    <div className="flex items-center justify-between gap-3 border-t border-border-subtle pt-3 text-xs">
                      <span className="text-text-secondary">
                        {usingMockData
                          ? `${samplePairs.length} mock pair(s) · ${highCount} high`
                          : 'Query live /plagiarism endpoint'}
                      </span>

                      <Link
                        to={`/instructor/plagiarism?problemId=${problem.id}`}
                        className="inline-flex items-center gap-1.5 font-medium text-accent hover:underline"
                      >
                        <span>Inspect Report</span>
                        <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
                      </Link>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </CardBody>
      </Card>
    </div>
  );
}
