import { Award, Clock, RefreshCw, Trophy } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Card, CardBody, CardHeader, CardTitle } from '../components/Card';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { getLeaderboard } from '../services/api';

export default function Leaderboard() {
  const [entries, setEntries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    getLeaderboard({ signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        setEntries(Array.isArray(data) ? data : []);
        setError(null);
      })
      .catch((err) => {
        if (err?.name !== 'AbortError' && !controller.signal.aborted) {
          setError(err?.message || 'Failed to load leaderboard.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });
    return () => controller.abort();
  }, [reloadTick]);

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    setReloadTick((t) => t + 1);
  };

  return (
    <div className="mx-auto max-w-5xl space-y-5">
      <div className="flex items-center justify-between gap-3">
        <div>
          <h2 className="flex items-center gap-2 text-lg font-semibold text-text-primary">
            <Trophy className="h-5 w-5 text-warning" aria-hidden="true" />
            Global Leaderboard
          </h2>
          <p className="text-sm text-text-secondary">
            Ranked by unique problems solved and average accepted execution speed.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
          className="inline-flex items-center gap-2 rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-primary hover:bg-card-hover disabled:opacity-50"
        >
          <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
          Refresh
        </button>
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Top Solvers</CardTitle>
        </CardHeader>
        <CardBody className="p-0">
          {loading ? (
            <div className="p-4">
              <LoadingSkeleton lines={5} />
            </div>
          ) : error ? (
            <div className="p-4">
              <ErrorState title="Could not load leaderboard" message={error} onRetry={handleRefresh} />
            </div>
          ) : entries.length === 0 ? (
            <div className="p-4">
              <EmptyState
                title="No rankings yet"
                description="Submit solutions to problems to appear on the leaderboard."
              />
            </div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left text-sm">
                <thead>
                  <tr className="border-b border-border-subtle bg-surface/80 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                    <th className="w-20 px-5 py-3.5">Rank</th>
                    <th className="px-5 py-3.5">Coder</th>
                    <th className="w-32 px-5 py-3.5">Solved</th>
                    <th className="w-36 px-5 py-3.5">Submissions</th>
                    <th className="w-32 px-5 py-3.5">Acceptance</th>
                    <th className="w-36 px-5 py-3.5">Avg Runtime</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-border-subtle">
                  {entries.map((row) => (
                    <tr key={row.userId} className="hover:bg-card-hover/60">
                      <td className="px-5 py-3.5 font-mono text-xs font-bold tabular-nums">
                        {row.rank <= 3 ? (
                          <span className="inline-flex items-center gap-1 text-warning">
                            <Award className="h-4 w-4" aria-hidden="true" />#{row.rank}
                          </span>
                        ) : (
                          `#${row.rank}`
                        )}
                      </td>
                      <td className="px-5 py-3.5">
                        <p className="font-medium text-text-primary">{row.displayName}</p>
                        <p className="text-xs text-text-muted">@{row.username}</p>
                      </td>
                      <td className="px-5 py-3.5 font-mono text-xs font-semibold text-success tabular-nums">
                        {row.solvedCount}
                      </td>
                      <td className="px-5 py-3.5 font-mono text-xs text-text-secondary tabular-nums">
                        {row.totalSubmissions}
                      </td>
                      <td className="px-5 py-3.5 font-mono text-xs text-text-secondary tabular-nums">
                        {Number(row.acceptanceRate ?? 0).toFixed(1)}%
                      </td>
                      <td className="px-5 py-3.5 font-mono text-xs text-text-secondary tabular-nums">
                        <span className="inline-flex items-center gap-1">
                          <Clock className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
                          {row.avgExecutionTimeMs} ms
                        </span>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </CardBody>
      </Card>
    </div>
  );
}
