import {
  AlertTriangle,
  Info,
  RefreshCw,
  Search,
  SlidersHorizontal,
  X,
} from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import CodeComparison from '../components/CodeComparison';
import FlaggedPairsTable from '../components/FlaggedPairsTable';
import SimilarityMatrix from '../components/SimilarityMatrix';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { getMockPlagiarismPairs } from '../data/mockPlagiarism';
import { MOCK_PROBLEMS } from '../data/mockProblems';
import { getPlagiarismReport, getProblems } from '../services/api';

const THRESHOLD_PRESETS = [0, 50, 75, 90];

export default function PlagiarismDashboard() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [problems, setProblems] = useState(MOCK_PROBLEMS);
  const paramProblemId = searchParams.get('problemId');

  const selectedProblemId =
    paramProblemId && problems.some((p) => String(p.id) === String(paramProblemId))
      ? String(paramProblemId)
      : paramProblemId || String(problems[0]?.id || '1');

  const [pairs, setPairs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [fallbackReason, setFallbackReason] = useState(null);
  const [reloadTick, setReloadTick] = useState(0);

  const [threshold, setThreshold] = useState(50);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedPair, setSelectedPair] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    getProblems({ signal: controller.signal })
      .then((list) => {
        if (controller.signal.aborted || list.length === 0) return;
        setProblems(list);
        const currentParam = new URLSearchParams(window.location.search).get('problemId');
        if (currentParam && !list.some((p) => String(p.id) === String(currentParam))) {
          setSearchParams({ problemId: String(list[0].id) }, { replace: true });
        }
      })
      .catch(() => {
        // Keep MOCK_PROBLEMS selector options if backend is offline
      });
    return () => controller.abort();
  }, [setSearchParams]);

  useEffect(() => {
    const controller = new AbortController();

    getPlagiarismReport(selectedProblemId, { signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        const sorted = [...data].sort(
          (a, b) => (b.similarityPercent || 0) - (a.similarityPercent || 0)
        );
        setPairs(sorted);
        setError(null);
        setFallbackReason(null);
        setSelectedPair(sorted[0] || null);
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;

        if (err?.isNetworkError || err?.status === 404) {
          const mockPairs = [...getMockPlagiarismPairs(selectedProblemId)].sort(
            (a, b) => (b.similarityPercent || 0) - (a.similarityPercent || 0)
          );
          setPairs(mockPairs);
          setSelectedPair(mockPairs[0] || null);
          setError(null);
          setFallbackReason(
            err?.status === 404
              ? 'Backend plagiarism endpoint returned 404 (pending backend implementation).'
              : 'Backend API is unreachable.'
          );
        } else {
          setPairs([]);
          setSelectedPair(null);
          setFallbackReason(null);
          setError(err?.message || 'Failed to load plagiarism report.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      });

    return () => controller.abort();
  }, [selectedProblemId, reloadTick]);

  const handleProblemChange = (nextId) => {
    setSearchParams({ problemId: nextId });
    setLoading(true);
    setError(null);
    setFallbackReason(null);
    setSelectedPair(null);
  };

  const handleRefresh = () => {
    setLoading(true);
    setError(null);
    setFallbackReason(null);
    setReloadTick((prev) => prev + 1);
  };

  const handleLoadMockFallback = () => {
    const mockPairs = [...getMockPlagiarismPairs(selectedProblemId)].sort(
      (a, b) => (b.similarityPercent || 0) - (a.similarityPercent || 0)
    );
    setError(null);
    setPairs(mockPairs);
    setSelectedPair(mockPairs[0] || null);
    setFallbackReason('Loaded sample mock plagiarism report.');
  };

  const filteredPairs = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return pairs.filter((pair) => {
      const meetsThreshold = (Number(pair.similarityPercent) || 0) >= threshold;
      if (!meetsThreshold) return false;
      if (!q) return true;
      return (
        String(pair.studentA).toLowerCase().includes(q) ||
        String(pair.studentB).toLowerCase().includes(q) ||
        String(pair.submissionAId).includes(q) ||
        String(pair.submissionBId).includes(q)
      );
    });
  }, [pairs, threshold, searchQuery]);

  const highRiskCount = useMemo(
    () => pairs.filter((p) => (Number(p.similarityPercent) || 0) >= 75).length,
    [pairs]
  );

  return (
    <div className="mx-auto max-w-6xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">
            Plagiarism Detection Report
          </h2>
          <p className="text-sm text-text-secondary">
            Filter flagged submission pairs by problem, student, and similarity threshold.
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
          Refresh Report
        </button>
      </div>

      <div
        role="note"
        className="flex items-start gap-2.5 rounded-xl border border-accent/25 bg-accent-muted/30 px-4 py-3 text-xs text-text-secondary"
      >
        <Info className="mt-0.5 h-4 w-4 shrink-0 text-accent" aria-hidden="true" />
        <p>
          <strong className="text-text-primary">Review Indicator Only:</strong>{' '}
          Similarity percentages highlight matching structure for instructor inspection and are not automatic proof of plagiarism.
        </p>
      </div>

      {fallbackReason ? (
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
              <strong className="text-warning">Mock Report Active:</strong>{' '}
              {fallbackReason} Showing sample pairs for Problem #{selectedProblemId}.
            </p>
          </div>
          <button
            type="button"
            onClick={handleRefresh}
            className="inline-flex shrink-0 items-center gap-1.5 self-start rounded-lg border border-warning/40 bg-card px-3 py-1.5 font-medium text-text-primary hover:bg-card-hover sm:self-auto"
          >
            <RefreshCw className="h-3 w-3" aria-hidden="true" />
            Retry Live API
          </button>
        </div>
      ) : null}

      {/* Filter Toolbar */}
      <div className="grid grid-cols-1 gap-4 rounded-xl border border-border-subtle bg-card p-4 lg:grid-cols-12 lg:items-end">
        <div className="lg:col-span-4">
          <label
            htmlFor="plagiarism-problem-select"
            className="mb-1.5 block text-xs font-medium text-text-secondary"
          >
            Problem
          </label>
          <select
            id="plagiarism-problem-select"
            value={selectedProblemId}
            onChange={(e) => handleProblemChange(e.target.value)}
            className="w-full rounded-lg border border-border-subtle bg-surface px-3 py-2 text-sm text-text-primary focus:border-accent focus:outline-none"
          >
            {problems.map((problem) => (
              <option key={problem.id} value={String(problem.id)}>
                #{problem.id} — {problem.title} ({problem.difficulty})
              </option>
            ))}
          </select>
        </div>

        <div className="lg:col-span-4">
          <label
            htmlFor="plagiarism-search"
            className="mb-1.5 block text-xs font-medium text-text-secondary"
          >
            Search Student or Submission ID
          </label>
          <div className="relative">
            <Search
              className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-text-muted"
              aria-hidden="true"
            />
            <input
              id="plagiarism-search"
              type="search"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="e.g. Alice or 42"
              className="w-full rounded-lg border border-border-subtle bg-surface py-2 pr-9 pl-9 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
            />
            {searchQuery ? (
              <button
                type="button"
                onClick={() => setSearchQuery('')}
                aria-label="Clear search"
                className="absolute top-1/2 right-2.5 -translate-y-1/2 rounded p-1 text-text-muted hover:text-text-primary"
              >
                <X className="h-3.5 w-3.5" aria-hidden="true" />
              </button>
            ) : null}
          </div>
        </div>

        <div className="space-y-2 lg:col-span-4">
          <div className="flex items-center justify-between text-xs">
            <label
              htmlFor="similarity-threshold"
              className="inline-flex items-center gap-1.5 font-medium text-text-secondary"
            >
              <SlidersHorizontal className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
              <span>Min Similarity Threshold</span>
            </label>
            <span className="font-mono font-semibold text-text-primary tabular-nums">
              {threshold}%+
            </span>
          </div>
          <input
            id="similarity-threshold"
            type="range"
            min="0"
            max="100"
            step="5"
            value={threshold}
            onChange={(e) => setThreshold(Number(e.target.value))}
            className="w-full accent-accent"
          />
          <div className="flex flex-wrap gap-1.5">
            {THRESHOLD_PRESETS.map((preset) => (
              <button
                key={preset}
                type="button"
                onClick={() => setThreshold(preset)}
                className={`rounded-md border px-2 py-0.5 text-[11px] font-medium transition-colors ${threshold === preset
                    ? 'border-accent bg-accent text-white'
                    : 'border-border-subtle bg-surface text-text-secondary hover:text-text-primary'
                  }`}
              >
                {preset === 0 ? 'All' : `${preset}%+`}
              </button>
            ))}
          </div>
        </div>
      </div>

      {/* Summary Strip */}
      <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
        <div className="rounded-xl border border-border-subtle bg-card px-4 py-3">
          <p className="text-xs text-text-secondary">Total Reported Pairs</p>
          <p className="mt-1 text-xl font-bold text-text-primary tabular-nums">
            {pairs.length}
          </p>
        </div>
        <div className="rounded-xl border border-border-subtle bg-card px-4 py-3">
          <p className="text-xs text-text-secondary">Matching Filters</p>
          <p className="mt-1 text-xl font-bold text-accent tabular-nums">
            {filteredPairs.length}
          </p>
        </div>
        <div className="rounded-xl border border-border-subtle bg-card px-4 py-3">
          <p className="text-xs text-text-secondary">High Similarity (75%+)</p>
          <p className="mt-1 text-xl font-bold text-danger tabular-nums">
            {highRiskCount}
          </p>
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton rows={5} label="Loading plagiarism report" />
      ) : error ? (
        <div className="space-y-3">
          <ErrorState
            title="Could not load plagiarism report"
            message={error}
            onRetry={handleRefresh}
          />
          <div className="flex justify-center">
            <button
              type="button"
              onClick={handleLoadMockFallback}
              className="rounded-lg border border-border-subtle bg-card px-3.5 py-2 text-xs font-medium text-text-secondary hover:bg-card-hover hover:text-text-primary"
            >
              Load Sample Mock Report
            </button>
          </div>
        </div>
      ) : pairs.length === 0 ? (
        <EmptyState
          title="No flagged pairs for this problem"
          description={`No submission pairs were reported for Problem #${selectedProblemId}.`}
        />
      ) : (
        <div className="space-y-5">
          <SimilarityMatrix
            pairs={pairs}
            threshold={threshold}
            selectedPair={selectedPair}
            onSelectPair={setSelectedPair}
          />

          {filteredPairs.length === 0 ? (
            <EmptyState
              icon={Search}
              title="No pairs match current filters"
              description={`Try lowering the similarity threshold (currently ${threshold}%+) or clearing your search query.`}
              action={
                <button
                  type="button"
                  onClick={() => {
                    setThreshold(0);
                    setSearchQuery('');
                  }}
                  className="rounded-lg bg-accent px-3.5 py-2 text-xs font-medium text-white hover:bg-accent-hover"
                >
                  Reset Filters
                </button>
              }
            />
          ) : (
            <FlaggedPairsTable
              pairs={filteredPairs}
              selectedPair={selectedPair}
              onSelectPair={setSelectedPair}
            />
          )}

          <CodeComparison
            pair={selectedPair}
            isMockReport={Boolean(fallbackReason)}
          />
        </div>
      )}
    </div>
  );
}
