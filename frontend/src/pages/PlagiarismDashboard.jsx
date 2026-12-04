import {
  AlertTriangle,
  Download,
  RefreshCw,
  Search,
  SlidersHorizontal,
  X,
} from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import CodeComparison from '../components/CodeComparison';
import CollusionClustersPanel from '../components/CollusionClustersPanel';
import FlaggedPairsTable from '../components/FlaggedPairsTable';
import SimilarityMatrix from '../components/SimilarityMatrix';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import { getMockPlagiarismPairs } from '../data/mockPlagiarism';
import { MOCK_PROBLEMS } from '../data/mockProblems';
import {
  getPlagiarismClusters,
  getPlagiarismReport,
  getProblems,
  IS_DEMO_MODE,
} from '../services/api';
import { escapeCsvCell } from '../utils/similarity';

const THRESHOLD_PRESETS = [0, 50, 75, 90];
const REVIEW_FILTERS = ['ALL', 'PENDING', 'CONFIRMED', 'DISMISSED'];

export default function PlagiarismDashboard() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [problems, setProblems] = useState(IS_DEMO_MODE ? MOCK_PROBLEMS : []);
  const [problemsLoaded, setProblemsLoaded] = useState(IS_DEMO_MODE);
  const paramProblemId = searchParams.get('problemId');

  const selectedProblemId =
    paramProblemId && problems.some((p) => String(p.id) === String(paramProblemId))
      ? String(paramProblemId)
      : paramProblemId || (problems[0]?.id ? String(problems[0].id) : '');

  const [pairs, setPairs] = useState([]);
  const [clusters, setClusters] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [isMockReport, setIsMockReport] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  const [threshold, setThreshold] = useState(50);
  const [reviewFilter, setReviewFilter] = useState('ALL');
  const [crossLanguage, setCrossLanguage] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedPair, setSelectedPair] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    getProblems({ signal: controller.signal })
      .then((list) => {
        if (controller.signal.aborted || list.length === 0) return;
        setProblems(list);
        setSearchParams((prev) => {
          const current = prev.get('problemId');
          if (current && list.some((p) => String(p.id) === String(current))) {
            return prev;
          }
          const next = new URLSearchParams(prev);
          next.set('problemId', String(list[0].id));
          return next;
        }, { replace: true });
      })
      .catch(() => {
        // Handled by main report fetch
      })
      .finally(() => {
        if (!controller.signal.aborted) setProblemsLoaded(true);
      });
    return () => controller.abort();
  }, [setSearchParams]);

  const clusterThreshold = Math.max(50, threshold);
  const canFetch = Boolean(selectedProblemId) && (Boolean(paramProblemId) || problemsLoaded);

  useEffect(() => {
    if (!canFetch) {
      return undefined;
    }
    const controller = new AbortController();

    getPlagiarismReport(selectedProblemId, { crossLanguage, signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        const sorted = [...data].sort(
          (a, b) =>
            ((b.combinedRiskScore ?? b.similarityPercent ?? 0) -
              (a.combinedRiskScore ?? a.similarityPercent ?? 0)) ||
            (b.similarityPercent || 0) - (a.similarityPercent || 0)
        );
        setPairs(sorted);
        setError(null);
        setIsMockReport(false);
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;

        if (err?.isNetworkError && IS_DEMO_MODE) {
          const mockPairs = [...getMockPlagiarismPairs(selectedProblemId)].sort(
            (a, b) => (b.similarityPercent || 0) - (a.similarityPercent || 0)
          );
          setPairs(mockPairs);
          setError(null);
          setIsMockReport(true);
        } else {
          setPairs([]);
          setIsMockReport(false);
          setError(err?.message || 'Failed to load plagiarism report.');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, [selectedProblemId, crossLanguage, reloadTick, canFetch]);

  useEffect(() => {
    if (!canFetch) {
      return undefined;
    }
    const controller = new AbortController();
    getPlagiarismClusters(selectedProblemId, {
      threshold: clusterThreshold,
      crossLanguage,
      signal: controller.signal,
    })
      .then((clusterData) => {
        if (!controller.signal.aborted) {
          setClusters(Array.isArray(clusterData) ? clusterData : []);
        }
      })
      .catch(() => {
        if (!controller.signal.aborted) {
          setClusters([]);
        }
      });
    return () => controller.abort();
  }, [selectedProblemId, crossLanguage, clusterThreshold, reloadTick, canFetch]);

  const effectiveLoading = loading && (!problemsLoaded || canFetch);
  const visibleClusters = canFetch ? clusters : [];

  const filteredPairs = useMemo(() => {
    if (!canFetch) return [];
    const query = searchQuery.trim().toLowerCase();
    return pairs.filter((pair) => {
      const effectiveScore = Math.max(pair.similarityPercent ?? 0, pair.combinedRiskScore ?? 0);
      const meetsThreshold = effectiveScore >= threshold;
      const matchesReview =
        reviewFilter === 'ALL' ||
        String(pair.reviewStatus || 'PENDING').toUpperCase() === reviewFilter;
      const matchesQuery =
        query === '' ||
        pair.studentA.toLowerCase().includes(query) ||
        pair.studentB.toLowerCase().includes(query) ||
        String(pair.submissionAId).includes(query) ||
        String(pair.submissionBId).includes(query);
      return meetsThreshold && matchesReview && matchesQuery;
    });
  }, [canFetch, pairs, threshold, reviewFilter, searchQuery]);

  const effectiveSelectedPair = useMemo(() => {
    if (filteredPairs.length === 0) return null;
    if (
      selectedPair &&
      filteredPairs.some(
        (p) =>
          (p.submissionAId === selectedPair.submissionAId &&
            p.submissionBId === selectedPair.submissionBId) ||
          (p.submissionAId === selectedPair.submissionBId &&
            p.submissionBId === selectedPair.submissionAId)
      )
    ) {
      return selectedPair;
    }
    return filteredPairs[0];
  }, [filteredPairs, selectedPair]);

  const handleReviewUpdated = (subAId, subBId, status, notes) => {
    setPairs((prev) =>
      prev.map((p) =>
        (p.submissionAId === subAId && p.submissionBId === subBId) ||
        (p.submissionAId === subBId && p.submissionBId === subAId)
          ? { ...p, reviewStatus: status, reviewNotes: notes }
          : p
      )
    );
  };

  const handleExportCsv = () => {
    const headers = [
      'SubmissionA',
      'StudentA',
      'SubmissionB',
      'StudentB',
      'Language',
      'Similarity%',
      'CombinedRisk%',
      'BehaviorScoreA',
      'SignalsA',
      'BehaviorScoreB',
      'SignalsB',
      'Status',
      'Notes',
    ];
    const lines = [
      headers.join(','),
      ...filteredPairs.map((p) =>
        [
          p.submissionAId,
          escapeCsvCell(p.studentA),
          p.submissionBId,
          escapeCsvCell(p.studentB),
          escapeCsvCell(p.language || ''),
          p.similarityPercent,
          p.combinedRiskScore ?? p.similarityPercent,
          p.telemetryA?.integrityScore ?? '',
          escapeCsvCell((p.telemetryA?.integritySignals || []).join('|')),
          p.telemetryB?.integrityScore ?? '',
          escapeCsvCell((p.telemetryB?.integritySignals || []).join('|')),
          escapeCsvCell(p.reviewStatus || 'PENDING'),
          escapeCsvCell(p.reviewNotes || ''),
        ].join(',')
      ),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `plagiarism-problem-${selectedProblemId}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const triggerReload = () => {
    setLoading(true);
    setReloadTick((t) => t + 1);
  };

  return (
    <div className="mx-auto max-w-7xl space-y-5">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-lg font-semibold text-text-primary">Plagiarism Detection</h2>
          <p className="text-sm text-text-secondary">
            Winnowing k-gram fingerprint analysis with boilerplate filtering and line-level diff inspection.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <select
            value={selectedProblemId}
            onChange={(e) => {
              setLoading(true);
              setSearchParams({ problemId: e.target.value });
            }}
            aria-label="Select problem"
            className="h-9 rounded-lg border border-border-subtle bg-card px-3 text-xs font-medium text-text-primary"
          >
            {problems.map((p) => (
              <option key={p.id} value={String(p.id)}>
                #{p.id} — {p.title}
              </option>
            ))}
          </select>

          <button
            type="button"
            onClick={() => {
              setLoading(true);
              setCrossLanguage((prev) => !prev);
            }}
            aria-pressed={crossLanguage}
            className={`inline-flex h-9 items-center gap-1.5 rounded-lg border px-3 text-xs font-medium transition-colors ${
              crossLanguage
                ? 'border-accent bg-accent/15 text-accent'
                : 'border-border-subtle bg-card text-text-primary hover:bg-card-hover'
            }`}
          >
            Cross-language
          </button>

          <button
            type="button"
            onClick={handleExportCsv}
            disabled={filteredPairs.length === 0}
            className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 text-xs font-medium text-text-primary hover:bg-card-hover disabled:opacity-40"
          >
            <Download className="h-3.5 w-3.5" />
            Export CSV
          </button>

          <button
            type="button"
            onClick={triggerReload}
            disabled={effectiveLoading}
            className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-3 text-xs font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${effectiveLoading ? 'animate-spin' : ''}`} />
            Refresh
          </button>
        </div>
      </div>

      {isMockReport ? (
        <div className="flex items-center gap-2 rounded-xl border border-warning/30 bg-warning-muted/40 px-4 py-2.5 text-xs text-text-primary">
          <AlertTriangle className="h-4 w-4 text-warning" />
          <span>Demo mode: showing simulated plagiarism report.</span>
        </div>
      ) : null}

      <div className="flex flex-col gap-3 rounded-xl border border-border-subtle bg-card p-3.5 lg:flex-row lg:items-center lg:justify-between">
        <div className="relative flex-1 lg:max-w-xs">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-3.5 w-3.5 -translate-y-1/2 text-text-muted" />
          <input
            type="search"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Filter by student or ID..."
            className="h-8 w-full rounded-lg border border-border-subtle bg-canvas pr-7 pl-8 text-xs text-text-primary"
          />
          {searchQuery ? (
            <button
              type="button"
              onClick={() => setSearchQuery('')}
              className="absolute top-1/2 right-2 -translate-y-1/2 text-text-muted"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          ) : null}
        </div>

        <div className="flex flex-wrap items-center gap-3">
          <div className="flex items-center gap-1.5 text-xs">
            <SlidersHorizontal className="h-3.5 w-3.5 text-text-muted" />
            <span className="text-text-secondary">Min:</span>
            {THRESHOLD_PRESETS.map((preset) => (
              <button
                key={preset}
                type="button"
                onClick={() => setThreshold(preset)}
                className={`rounded-md px-2 py-1 text-xs font-medium ${
                  threshold === preset
                    ? 'bg-accent text-white'
                    : 'bg-surface text-text-secondary hover:text-text-primary'
                }`}
              >
                {preset}%
              </button>
            ))}
          </div>

          <select
            value={reviewFilter}
            onChange={(e) => setReviewFilter(e.target.value)}
            aria-label="Filter by review status"
            className="h-8 rounded-lg border border-border-subtle bg-canvas px-2.5 text-xs text-text-primary"
          >
            {REVIEW_FILTERS.map((rf) => (
              <option key={rf} value={rf}>
                Review: {rf}
              </option>
            ))}
          </select>
        </div>
      </div>

      {effectiveLoading ? (
        <LoadingSkeleton rows={6} />
      ) : error ? (
        <ErrorState
          title="Could not load plagiarism report"
          message={error}
          onRetry={triggerReload}
        />
      ) : filteredPairs.length === 0 ? (
        <EmptyState
          title="No flagged pairs match filters"
          description="Lower the similarity threshold or select another problem."
        />
      ) : (
        <div className="space-y-5">
          <CollusionClustersPanel
            clusters={visibleClusters}
            threshold={clusterThreshold}
            onSelectEdge={(edgePair) => {
              const found = pairs.find(
                (p) =>
                  (p.submissionAId === edgePair.submissionAId &&
                    p.submissionBId === edgePair.submissionBId) ||
                  (p.submissionAId === edgePair.submissionBId &&
                    p.submissionBId === edgePair.submissionAId)
              );
              setSelectedPair(found || edgePair);
            }}
          />
          <FlaggedPairsTable
            pairs={filteredPairs}
            selectedPair={effectiveSelectedPair}
            onSelectPair={setSelectedPair}
          />
          <CodeComparison
            problemId={selectedProblemId}
            pair={effectiveSelectedPair}
            isMockReport={isMockReport}
            onReviewUpdated={handleReviewUpdated}
          />
          <SimilarityMatrix
            pairs={filteredPairs}
            threshold={threshold}
            selectedPair={effectiveSelectedPair}
            onSelectPair={setSelectedPair}
          />
        </div>
      )}
    </div>
  );
}
