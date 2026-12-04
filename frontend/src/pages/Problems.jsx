import { AlertTriangle, CheckCircle2, CircleDot, RefreshCw, Search, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import ProblemsTable from '../components/ProblemsTable';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { useAuth } from '../context/authContextStore';
import { MOCK_PROBLEMS } from '../data/mockProblems';
import { getProblems, IS_DEMO_MODE } from '../services/api';

const DIFFICULTIES = ['ALL', 'EASY', 'MEDIUM', 'HARD'];
const PROBLEM_TYPES = ['ALL', 'STANDARD', 'DEBUGGING', 'PARTIAL'];
const STATUS_FILTERS = ['ALL', 'SOLVED', 'UNSOLVED'];
const DIFFICULTY_RANK = { EASY: 1, MEDIUM: 2, HARD: 3 };

export default function Problems() {
  const { loading: authLoading } = useAuth();
  const [problems, setProblems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [usingMockData, setUsingMockData] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedDifficulty, setSelectedDifficulty] = useState('ALL');
  const [selectedType, setSelectedType] = useState('ALL');
  const [selectedTag, setSelectedTag] = useState('ALL');
  const [showAllTags, setShowAllTags] = useState(false);
  const [selectedStatus, setSelectedStatus] = useState('ALL');
  const [sortBy, setSortBy] = useState('id');

  useEffect(() => {
    if (authLoading) return;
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

        if (err?.isNetworkError && IS_DEMO_MODE) {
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
  }, [reloadTick, authLoading]);

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    setUsingMockData(false);
    setReloadTick((prev) => prev + 1);
  };

  const allTags = useMemo(() => {
    const set = new Set();
    for (const p of problems) {
      if (Array.isArray(p.tags)) {
        p.tags.forEach((t) => set.add(t));
      }
    }
    return ['ALL', ...Array.from(set).sort()];
  }, [problems]);

  const progress = useMemo(() => {
    const solved = problems.filter((p) => p.userStatus === 'SOLVED').length;
    const attempted = problems.filter((p) => p.userStatus === 'ATTEMPTED').length;
    return { solved, attempted, total: problems.length };
  }, [problems]);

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
    const list = problems.filter((problem) => {
      const matchesDifficulty =
        selectedDifficulty === 'ALL' ||
        String(problem.difficulty).toUpperCase() === selectedDifficulty;
      const matchesType =
        selectedType === 'ALL' ||
        String(problem.problemType || 'STANDARD').toUpperCase() === selectedType;
      const matchesTag =
        selectedTag === 'ALL' ||
        (Array.isArray(problem.tags) && problem.tags.includes(selectedTag));
      const matchesStatus =
        selectedStatus === 'ALL' ||
        (selectedStatus === 'SOLVED'
          ? problem.userStatus === 'SOLVED'
          : problem.userStatus !== 'SOLVED');
      const matchesSearch =
        query === '' ||
        String(problem.title).toLowerCase().includes(query) ||
        (Array.isArray(problem.tags) &&
          problem.tags.some((t) => t.toLowerCase().includes(query)));
      return matchesDifficulty && matchesType && matchesTag && matchesStatus && matchesSearch;
    });

    return [...list].sort((a, b) => {
      if (sortBy === 'title') return a.title.localeCompare(b.title);
      if (sortBy === 'difficulty') {
        return (DIFFICULTY_RANK[a.difficulty] ?? 9) - (DIFFICULTY_RANK[b.difficulty] ?? 9);
      }
      if (sortBy === 'acceptance') {
        return (b.acceptanceRate ?? 0) - (a.acceptanceRate ?? 0);
      }
      return Number(a.id) - Number(b.id);
    });
  }, [problems, searchQuery, selectedDifficulty, selectedType, selectedTag, selectedStatus, sortBy]);

  const hasActiveFilters =
    searchQuery.trim() !== '' ||
    selectedDifficulty !== 'ALL' ||
    selectedType !== 'ALL' ||
    selectedTag !== 'ALL' ||
    selectedStatus !== 'ALL';

  const clearFilters = () => {
    setSearchQuery('');
    setSelectedDifficulty('ALL');
    setSelectedType('ALL');
    setSelectedTag('ALL');
    setSelectedStatus('ALL');
  };

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">Problem Set</h2>
          <p className="text-sm text-text-secondary">
            Select a problem to open the IDE and submit Java 21, C, or Python 3 solutions.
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

      {!loading && problems.length > 0 ? (
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-xl border border-border-subtle bg-card px-4 py-3 text-xs">
          <div className="flex flex-wrap items-center gap-4">
            <span className="inline-flex items-center gap-1.5 font-medium text-text-primary">
              <CheckCircle2 className="h-4 w-4 text-success" aria-hidden="true" />
              <span>
                {progress.solved} / {progress.total} Solved
              </span>
            </span>
            <span className="inline-flex items-center gap-1.5 text-text-secondary">
              <CircleDot className="h-4 w-4 text-warning" aria-hidden="true" />
              <span>{progress.attempted} Attempted</span>
            </span>
          </div>

          <div className="flex items-center gap-2">
            <div className="h-2 w-36 overflow-hidden rounded-full bg-canvas">
              <div
                className="h-full rounded-full bg-success transition-all"
                style={{
                  width: `${progress.total > 0 ? (progress.solved / progress.total) * 100 : 0}%`,
                }}
              />
            </div>
            <span className="font-mono text-[11px] text-text-secondary tabular-nums">
              {progress.total > 0 ? Math.round((progress.solved / progress.total) * 100) : 0}%
            </span>
          </div>
        </div>
      ) : null}

      {usingMockData ? (
        <div
          role="status"
          className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-warning/30 bg-warning-muted/40 px-4 py-3 text-xs"
        >
          <div className="flex items-center gap-2.5 text-text-primary">
            <AlertTriangle className="h-4 w-4 shrink-0 text-warning" aria-hidden="true" />
            <span>Demo mode: displaying offline sample problems.</span>
          </div>
          <button
            type="button"
            onClick={handleRefresh}
            className="rounded-md border border-warning/40 bg-card px-2.5 py-1 font-medium text-text-primary hover:bg-card-hover"
          >
            Reconnect
          </button>
        </div>
      ) : null}

      <div className="space-y-3">
        <div className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
          <div className="relative flex-1 lg:max-w-sm">
            <Search
              className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted"
              aria-hidden="true"
            />
            <input
              type="search"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search problems or tags..."
              aria-label="Search problems"
              className="h-9 w-full rounded-lg border border-border-subtle bg-card pr-8 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
            />
            {searchQuery ? (
              <button
                type="button"
                onClick={() => setSearchQuery('')}
                aria-label="Clear search"
                className="absolute top-1/2 right-2.5 -translate-y-1/2 text-text-muted hover:text-text-primary"
              >
                <X className="h-3.5 w-3.5" aria-hidden="true" />
              </button>
            ) : null}
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <div className="flex flex-wrap items-center gap-1" role="group" aria-label="Filter by difficulty">
              {DIFFICULTIES.map((diff) => {
                const active = selectedDifficulty === diff;
                return (
                  <button
                    key={diff}
                    type="button"
                    onClick={() => setSelectedDifficulty(diff)}
                    aria-pressed={active}
                    className={`rounded-lg border px-2.5 py-1.5 text-xs font-medium transition-colors ${
                      active
                        ? 'border-accent bg-accent-muted text-accent'
                        : 'border-border-subtle bg-card text-text-secondary hover:bg-card-hover hover:text-text-primary'
                    }`}
                  >
                    {diff} ({difficultyCounts[diff] ?? 0})
                  </button>
                );
              })}
            </div>

            <select
              value={selectedType}
              onChange={(e) => setSelectedType(e.target.value)}
              aria-label="Filter by problem mode"
              className="h-8 rounded-lg border border-border-subtle bg-card px-2.5 text-xs text-text-primary focus:border-accent focus:outline-none"
            >
              {PROBLEM_TYPES.map((pt) => (
                <option key={pt} value={pt}>
                  Mode: {pt}
                </option>
              ))}
            </select>

            <select
              value={selectedStatus}
              onChange={(e) => setSelectedStatus(e.target.value)}
              aria-label="Filter by status"
              className="h-8 rounded-lg border border-border-subtle bg-card px-2.5 text-xs text-text-primary"
            >
              {STATUS_FILTERS.map((st) => (
                <option key={st} value={st}>
                  Status: {st}
                </option>
              ))}
            </select>

            <select
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value)}
              aria-label="Sort problems"
              className="h-8 rounded-lg border border-border-subtle bg-card px-2.5 text-xs text-text-primary"
            >
              <option value="id">Sort: ID</option>
              <option value="title">Sort: Title</option>
              <option value="difficulty">Sort: Difficulty</option>
              <option value="acceptance">Sort: Acceptance</option>
            </select>
          </div>
        </div>

        {allTags.length > 1 ? (
          <div className="flex flex-wrap items-center gap-1.5">
            {(showAllTags
              ? allTags
              : allTags.filter((tag, idx) => idx < 10 || tag === selectedTag)
            ).map((tag) => (
              <button
                key={tag}
                type="button"
                onClick={() => setSelectedTag(tag)}
                aria-pressed={selectedTag === tag}
                className={`rounded-full border px-2.5 py-0.5 text-[11px] font-medium transition-colors ${
                  selectedTag === tag
                    ? 'border-accent bg-accent-muted text-accent'
                    : 'border-border-subtle bg-surface text-text-secondary hover:text-text-primary'
                }`}
              >
                {tag === 'ALL' ? 'All Tags' : tag}
              </button>
            ))}
            {allTags.length > 10 ? (
              <button
                type="button"
                onClick={() => setShowAllTags((prev) => !prev)}
                className="rounded-full border border-dashed border-border-strong px-2.5 py-0.5 text-[11px] font-medium text-accent transition-colors hover:bg-card-hover"
              >
                {showAllTags ? 'Show fewer' : `+${allTags.length - 10} more tags`}
              </button>
            ) : null}
          </div>
        ) : null}
      </div>

      {loading ? (
        <LoadingSkeleton lines={5} />
      ) : error ? (
        <ErrorState title="Could not load problems" message={error} onRetry={handleRefresh} />
      ) : problems.length === 0 ? (
        <EmptyState
          title="No problems available"
          description="No coding problems have been published yet."
          action={
            <button
              type="button"
              onClick={handleRefresh}
              className="inline-flex items-center gap-2 rounded-lg bg-accent px-3.5 py-2 text-xs font-medium text-white hover:bg-accent-hover"
            >
              Refresh Problems
            </button>
          }
        />
      ) : filteredProblems.length === 0 ? (
        <EmptyState
          title="No matching problems"
          description="Try clearing your search query or switching difficulty/tag filters."
          action={
            hasActiveFilters ? (
              <button
                type="button"
                onClick={clearFilters}
                className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-primary hover:bg-card-hover"
              >
                Clear Filters
              </button>
            ) : null
          }
        />
      ) : (
        <ProblemsTable problems={filteredProblems} />
      )}
    </div>
  );
}
