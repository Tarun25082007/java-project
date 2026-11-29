import { AlertTriangle, RefreshCw, Search, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import ProblemsTable from '../components/ProblemsTable';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { MOCK_PROBLEMS } from '../data/mockProblems';
import { getProblems } from '../services/api';

const DIFFICULTIES = ['ALL', 'EASY', 'MEDIUM', 'HARD'];

export default function Problems() {
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [usingMockData, setUsingMockData] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedDifficulty, setSelectedDifficulty] = useState('ALL');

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
          setError(err?.message || 'Failed to load problems from the server.');
          setProblems([]);
          setUsingMockData(false);
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      });

    return () => controller.abort();
  }, [reloadTick]);

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    setUsingMockData(false);
    setReloadTick((prev) => prev + 1);
  };

  const handleUseMockFallback = () => {
    setError(null);
    setProblems(MOCK_PROBLEMS);
    setUsingMockData(true);
  };

  const difficultyCounts = useMemo(() => {
    const counts = { ALL: problems.length, EASY: 0, MEDIUM: 0, HARD: 0 };
    for (const problem of problems) {
      const key = typeof problem.difficulty === 'string' ? problem.difficulty.toUpperCase() : '';
      if (key in counts) counts[key] += 1;
    }
    return counts;
  }, [problems]);

  const filteredProblems = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();
    return problems.filter((problem) => {
      const matchesDifficulty =
        selectedDifficulty === 'ALL' ||
        String(problem.difficulty).toUpperCase() === selectedDifficulty;
      const matchesSearch =
        query === '' || String(problem.title).toLowerCase().includes(query);
      return matchesDifficulty && matchesSearch;
    });
  }, [problems, searchQuery, selectedDifficulty]);

  const hasActiveFilters = searchQuery.trim() !== '' || selectedDifficulty !== 'ALL';

  const clearFilters = () => {
    setSearchQuery('');
    setSelectedDifficulty('ALL');
  };

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">
            Problem Set
          </h2>
          <p className="text-sm text-text-secondary">
            Select a problem to open the coding workspace and submit Java or C solutions.
          </p>
        </div>

        <button
          type="button"
          onClick={handleRefresh}
          disabled={loading}
          className="inline-flex items-center gap-2 self-start rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover disabled:opacity-50 sm:self-auto"
        >
          <RefreshCw
            className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`}
            aria-hidden="true"
          />
          Refresh
        </button>
      </div>

      {usingMockData ? (
        <div
          role="status"
          className="flex flex-col gap-3 rounded-xl border border-warning/30 bg-warning-muted/40 px-4 py-3 text-xs sm:flex-row sm:items-center sm:justify-between"
        >
          <div className="flex items-start gap-2.5 sm:items-center">
            <AlertTriangle
              className="mt-0.5 h-4 w-4 shrink-0 text-warning sm:mt-0"
              aria-hidden="true"
            />
            <p className="text-text-primary">
              <span className="font-semibold text-warning">Offline Mock Data:</span>{' '}
              Backend API is unreachable. Showing sample problems for frontend preview.
            </p>
          </div>
          <button
            type="button"
            onClick={handleRefresh}
            className="inline-flex shrink-0 items-center gap-1.5 self-start rounded-lg border border-warning/40 bg-card px-3 py-1.5 font-medium text-text-primary transition-colors hover:bg-card-hover sm:self-auto"
          >
            <RefreshCw className="h-3 w-3" aria-hidden="true" />
            Retry Live API
          </button>
        </div>
      ) : null}

      <div className="flex flex-col gap-3 rounded-xl border border-border-subtle bg-card p-4 lg:flex-row lg:items-center lg:justify-between">
        <div className="relative flex-1 lg:max-w-md">
          <Search
            className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted"
            aria-hidden="true"
          />
          <input
            type="search"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search problems by title..."
            aria-label="Search problems by title"
            className="w-full rounded-lg border border-border-subtle bg-surface py-2 pr-9 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
          />
          {searchQuery ? (
            <button
              type="button"
              onClick={() => setSearchQuery('')}
              aria-label="Clear search query"
              className="absolute top-1/2 right-2.5 -translate-y-1/2 rounded p-1 text-text-muted hover:text-text-primary"
            >
              <X className="h-3.5 w-3.5" aria-hidden="true" />
            </button>
          ) : null}
        </div>

        <div
          className="flex flex-wrap items-center gap-1.5"
          role="group"
          aria-label="Filter by difficulty"
        >
          {DIFFICULTIES.map((difficulty) => {
            const active = selectedDifficulty === difficulty;
            return (
              <button
                key={difficulty}
                type="button"
                onClick={() => setSelectedDifficulty(difficulty)}
                aria-pressed={active}
                className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-1.5 text-xs font-medium transition-colors ${
                  active
                    ? 'border-accent bg-accent text-white'
                    : 'border-border-subtle bg-surface text-text-secondary hover:bg-card-hover hover:text-text-primary'
                }`}
              >
                <span>{difficulty === 'ALL' ? 'All' : difficulty}</span>
                <span
                  className={`rounded px-1.5 py-0.5 text-[10px] tabular-nums ${
                    active ? 'bg-white/20 text-white' : 'bg-card text-text-muted'
                  }`}
                >
                  {difficultyCounts[difficulty]}
                </span>
              </button>
            );
          })}
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton rows={6} label="Loading problems" />
      ) : error ? (
        <div className="space-y-3">
          <ErrorState
            title="Could not load problems"
            message={error}
            onRetry={handleRefresh}
          />
          <div className="flex justify-center">
            <button
              type="button"
              onClick={handleUseMockFallback}
              className="rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
            >
              Load Sample Mock Problems
            </button>
          </div>
        </div>
      ) : problems.length === 0 ? (
        <EmptyState
          title="No problems available"
          description="No programming problems have been returned by the server yet."
          action={
            <button
              type="button"
              onClick={handleUseMockFallback}
              className="rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
            >
              Load Sample Mock Problems
            </button>
          }
        />
      ) : filteredProblems.length === 0 ? (
        <EmptyState
          icon={Search}
          title="No matching problems"
          description={`No problems matched "${searchQuery || selectedDifficulty}".`}
          action={
            hasActiveFilters ? (
              <button
                type="button"
                onClick={clearFilters}
                className="rounded-lg bg-accent px-3.5 py-2 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
              >
                Clear filters
              </button>
            ) : null
          }
        />
      ) : (
        <div className="space-y-2.5">
          <p className="text-xs text-text-secondary tabular-nums">
            Showing {filteredProblems.length} of {problems.length} problems
          </p>
          <ProblemsTable problems={filteredProblems} />
        </div>
      )}
    </div>
  );
}
