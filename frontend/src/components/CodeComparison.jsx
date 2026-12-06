import { DiffEditor } from '@monaco-editor/react';
import { AlertTriangle, CheckCircle2, Code2, Eye, EyeOff, History, Save } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { toast } from 'sonner';
import { getMockCodeComparison } from '../data/mockPlagiarism';
import {
  getPlagiarismComparison,
  getPlagiarismPairTimelines,
  updatePlagiarismReview,
} from '../services/api';
import { getLanguageConfig } from '../utils/codeTemplates';
import { Card, CardBody, CardHeader, CardTitle } from './Card';
import DarkSelect from './DarkSelect';
import { IntegrityBadge, TelemetrySummaryPanel } from './IntegrityBadge';
import SimilarityBadge from './SimilarityBadge';
import { LoadingSkeleton } from './StatusState';
import VerdictBadge from './VerdictBadge';

function handleDiffBeforeMount(monaco) {
  monaco.editor.defineTheme('codejudge-dark', {
    base: 'vs-dark',
    inherit: true,
    rules: [],
    colors: {
      'editor.background': '#0B1120',
      'editor.foreground': '#F8FAFC',
      'editor.lineHighlightBackground': '#111827',
      'editor.selectionBackground': '#1D4ED844',
      'editorLineNumber.foreground': '#475569',
      'editorLineNumber.activeForeground': '#94A3B8',
      'editorGutter.background': '#0B1120',
      'editorCursor.foreground': '#3B82F6',
      'editorIndentGuide.background1': '#1E293B',
      'editorIndentGuide.activeBackground1': '#334155',
    },
  });
}

function CodePane({ studentName, submissionId, language, code, matchedLines, highlightMatches }) {
  const lines = (code || '').split('\n');
  const matchedSet = new Set(matchedLines || []);

  return (
    <div className="flex min-w-0 flex-col overflow-hidden rounded-xl border border-border-subtle bg-canvas">
      <div className="flex items-center justify-between gap-2 border-b border-border-subtle bg-surface px-3.5 py-2.5">
        <div className="min-w-0">
          <p className="truncate text-xs font-semibold text-text-primary">{studentName}</p>
          <p className="font-mono text-[11px] text-text-secondary">Submission #{submissionId}</p>
        </div>
        {language ? (
          <span className="rounded border border-border-subtle bg-card px-2 py-0.5 font-mono text-[11px] text-text-secondary">
            {language}
          </span>
        ) : null}
      </div>

      <div className="max-h-96 overflow-auto py-2 font-mono text-xs leading-6">
        {lines.map((line, index) => {
          const lineNumber = index + 1;
          const isMatched = highlightMatches && matchedSet.has(lineNumber);
          return (
            <div
              key={lineNumber}
              className={`flex px-3 ${
                isMatched
                  ? 'border-l-2 border-warning bg-warning-muted/35 text-text-primary'
                  : 'border-l-2 border-transparent text-text-secondary'
              }`}
            >
              <span className="mr-4 w-7 shrink-0 select-none text-right text-text-muted tabular-nums">
                {lineNumber}
              </span>
              <span className="whitespace-pre">{line || ' '}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

function AttemptTimelineColumn({ studentName, attempts }) {
  return (
    <div className="rounded-xl border border-border-subtle bg-canvas p-3.5 text-xs">
      <div className="mb-3 flex items-center justify-between gap-2">
        <span className="font-semibold text-text-primary">{studentName}</span>
        <span className="font-mono text-[11px] text-text-muted">
          {(attempts || []).length} {(attempts || []).length === 1 ? 'attempt' : 'attempts'}
        </span>
      </div>

      {!attempts || attempts.length === 0 ? (
        <p className="text-text-muted">No submission history recorded.</p>
      ) : (
        <ol className="space-y-2.5 border-l border-border-subtle pl-3.5">
          {attempts.map((attempt) => (
            <li key={attempt.submissionId} className="relative space-y-1">
              <span
                className={`absolute top-1.5 -left-[19px] h-2.5 w-2.5 rounded-full border border-canvas ${
                  attempt.abruptJump
                    ? 'bg-danger'
                    : attempt.verdict === 'ACCEPTED'
                      ? 'bg-success'
                      : 'bg-text-muted'
                }`}
                aria-hidden="true"
              />
              <div className="flex flex-wrap items-center justify-between gap-1.5">
                <div className="flex flex-wrap items-center gap-1.5">
                  <span className="font-mono text-[11px] font-semibold text-text-primary">
                    #{attempt.submissionId}
                  </span>
                  <VerdictBadge verdict={attempt.verdict} />
                  <span className="font-mono text-[10px] text-text-muted">{attempt.language}</span>
                </div>
                {attempt.integrityScore != null ? (
                  <IntegrityBadge
                    compact
                    level={attempt.integrityLevel}
                    score={attempt.integrityScore}
                  />
                ) : null}
              </div>

              <div className="flex flex-wrap items-center gap-2 text-[11px] text-text-secondary">
                {attempt.totalCount ? (
                  <span className="font-mono tabular-nums">
                    {attempt.passedCount ?? 0}/{attempt.totalCount} cases
                  </span>
                ) : null}
                {attempt.similarityFromPrevious != null ? (
                  <span className="font-mono tabular-nums">
                    {attempt.similarityFromPrevious}% vs prev
                  </span>
                ) : (
                  <span>Initial attempt</span>
                )}
                {attempt.createdAt ? (
                  <span className="text-text-muted">
                    {new Date(attempt.createdAt).toLocaleTimeString()}
                  </span>
                ) : null}
              </div>

              {attempt.abruptJump ? (
                <div className="flex items-start gap-1.5 rounded-lg border border-danger/30 bg-danger-muted/40 px-2.5 py-1.5 text-[11px] text-danger">
                  <AlertTriangle className="mt-0.5 h-3.5 w-3.5 shrink-0" aria-hidden="true" />
                  <span>{attempt.jumpReason || 'Abrupt failed-to-AC transition detected'}</span>
                </div>
              ) : null}
            </li>
          ))}
        </ol>
      )}
    </div>
  );
}

export default function CodeComparison({
  problemId,
  pair,
  isMockReport = false,
  onReviewUpdated,
}) {
  const [highlightMatches, setHighlightMatches] = useState(true);
  const [viewMode, setViewMode] = useState('matched'); // 'matched' | 'diff' | 'timelines'
  const [loadedState, setLoadedState] = useState({ key: null, comparison: null, timelines: null });
  const [reviewEdits, setReviewEdits] = useState({ key: null, status: null, notes: null });
  const [savingReview, setSavingReview] = useState(false);

  const pairKey = pair ? `${problemId}:${pair.submissionAId}:${pair.submissionBId}` : null;

  useEffect(() => {
    if (!pair || isMockReport) return;

    const controller = new AbortController();
    Promise.all([
      getPlagiarismComparison(problemId, pair.submissionAId, pair.submissionBId, {
        signal: controller.signal,
      }),
      getPlagiarismPairTimelines(problemId, pair.submissionAId, pair.submissionBId, {
        signal: controller.signal,
      }).catch(() => null),
    ])
      .then(([data, timelineData]) => {
        if (controller.signal.aborted) return;
        setLoadedState({ key: pairKey, comparison: data, timelines: timelineData });
      })
      .catch((err) => {
        if (err?.name !== 'AbortError' && !controller.signal.aborted) {
          toast.error(err?.message || 'Failed to load code comparison');
          setLoadedState({ key: pairKey, comparison: null, timelines: null });
        }
      });

    return () => controller.abort();
  }, [problemId, pair, pairKey, isMockReport]);

  const comparison = useMemo(() => {
    if (!pair) return null;
    if (isMockReport) {
      return getMockCodeComparison(pair.submissionAId, pair.submissionBId);
    }
    return loadedState.key === pairKey ? loadedState.comparison : null;
  }, [pair, isMockReport, loadedState, pairKey]);

  const timelines = !isMockReport && loadedState.key === pairKey ? loadedState.timelines : null;
  const loading = Boolean(pair && !isMockReport && loadedState.key !== pairKey);
  const reviewStatus =
    (reviewEdits.key === pairKey && reviewEdits.status !== null
      ? reviewEdits.status
      : comparison?.reviewStatus || pair?.reviewStatus) || 'PENDING';
  const reviewNotes =
    (reviewEdits.key === pairKey && reviewEdits.notes !== null
      ? reviewEdits.notes
      : comparison?.reviewNotes ?? pair?.reviewNotes) || '';

  const setReviewStatus = (status) =>
    setReviewEdits((prev) => ({
      key: pairKey,
      status,
      notes: prev.key === pairKey ? prev.notes : null,
    }));

  const setReviewNotes = (notes) =>
    setReviewEdits((prev) => ({
      key: pairKey,
      status: prev.key === pairKey ? prev.status : null,
      notes,
    }));

  if (!pair) return null;

  const handleSaveReview = async (e) => {
    e.preventDefault();
    if (isMockReport) {
      toast.info('Review persistence requires live backend');
      return;
    }
    setSavingReview(true);
    try {
      const updated = await updatePlagiarismReview(problemId, {
        submissionAId: pair.submissionAId,
        submissionBId: pair.submissionBId,
        status: reviewStatus,
        notes: reviewNotes,
      });
      setLoadedState((prev) =>
        prev.key === pairKey && prev.comparison
          ? {
              ...prev,
              comparison: {
                ...prev.comparison,
                reviewStatus: updated.status,
                reviewNotes: updated.notes,
              },
            }
          : prev
      );
      setReviewEdits({ key: pairKey, status: null, notes: null });
      toast.success(`Review saved as ${updated.status}`);
      onReviewUpdated?.(pair.submissionAId, pair.submissionBId, updated.status, updated.notes);
    } catch (err) {
      toast.error(err?.message || 'Failed to save review');
    } finally {
      setSavingReview(false);
    }
  };

  const matchedCount = comparison?.matchedLinesA?.length || pair.matchedLineCount || 0;
  const telemetryA = comparison?.telemetryA || pair.telemetryA || null;
  const telemetryB = comparison?.telemetryB || pair.telemetryB || null;
  const combinedRisk = comparison?.combinedRiskScore ?? pair.combinedRiskScore;

  return (
    <Card>
      <CardHeader className="flex-wrap gap-2">
        <div className="flex flex-wrap items-center gap-3">
          <CardTitle className="flex items-center gap-2">
            <Code2 className="h-4 w-4 text-accent" aria-hidden="true" />
            <span>
              {pair.studentA} (#{pair.submissionAId}) vs {pair.studentB} (#{pair.submissionBId})
            </span>
          </CardTitle>
          <SimilarityBadge similarityPercent={pair.similarityPercent} />
          {combinedRisk != null ? (
            <span className="rounded-full border border-border-subtle bg-surface px-2.5 py-0.5 font-mono text-[11px] font-medium text-text-secondary tabular-nums">
              Combined Risk: {combinedRisk}%
            </span>
          ) : null}
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="flex rounded-lg border border-border-subtle bg-surface p-0.5 text-xs">
            <button
              type="button"
              onClick={() => setViewMode('matched')}
              className={`rounded-md px-2.5 py-1 font-medium ${
                viewMode === 'matched' ? 'bg-accent text-white' : 'text-text-secondary'
              }`}
            >
              Matched Lines
            </button>
            <button
              type="button"
              onClick={() => setViewMode('diff')}
              className={`rounded-md px-2.5 py-1 font-medium ${
                viewMode === 'diff' ? 'bg-accent text-white' : 'text-text-secondary'
              }`}
            >
              Monaco Diff
            </button>
            <button
              type="button"
              onClick={() => setViewMode('timelines')}
              className={`inline-flex items-center gap-1 rounded-md px-2.5 py-1 font-medium ${
                viewMode === 'timelines' ? 'bg-accent text-white' : 'text-text-secondary'
              }`}
            >
              <History className="h-3 w-3" aria-hidden="true" />
              Timelines
            </button>
          </div>

          {viewMode === 'matched' ? (
            <button
              type="button"
              onClick={() => setHighlightMatches((prev) => !prev)}
              className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-surface px-2.5 py-1.5 text-xs font-medium text-text-primary hover:bg-card-hover"
            >
              {highlightMatches ? <EyeOff className="h-3.5 w-3.5" /> : <Eye className="h-3.5 w-3.5" />}
              <span>{highlightMatches ? 'Hide Highlights' : 'Highlight Matches'}</span>
            </button>
          ) : null}
        </div>
      </CardHeader>

      <CardBody className="space-y-4">
        {loading ? (
          <LoadingSkeleton lines={6} />
        ) : comparison ? (
          <>
            <p className="text-xs text-text-secondary">
              Highlighted lines indicate matching winnowing k-gram fingerprints ({matchedCount} matched lines).
            </p>

            {(telemetryA || telemetryB) ? (
              <div className="grid grid-cols-1 gap-3 lg:grid-cols-2">
                <TelemetrySummaryPanel studentName={pair.studentA} telemetry={telemetryA} />
                <TelemetrySummaryPanel studentName={pair.studentB} telemetry={telemetryB} />
              </div>
            ) : null}

            {viewMode === 'timelines' ? (
              timelines ? (
                <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
                  <AttemptTimelineColumn
                    studentName={timelines.studentA || pair.studentA}
                    attempts={timelines.attemptsA}
                  />
                  <AttemptTimelineColumn
                    studentName={timelines.studentB || pair.studentB}
                    attempts={timelines.attemptsB}
                  />
                </div>
              ) : (
                <p className="rounded-xl border border-border-subtle bg-surface p-4 text-xs text-text-secondary">
                  Attempt timeline analysis is available when connected to the live backend.
                </p>
              )
            ) : viewMode === 'diff' ? (
              <div className="h-96 overflow-hidden rounded-xl border border-border-subtle">
                <DiffEditor
                  height="100%"
                  theme="codejudge-dark"
                  beforeMount={handleDiffBeforeMount}
                  language={getLanguageConfig(comparison.languageA || pair.language).monacoLanguage}
                  original={comparison.codeA || ''}
                  modified={comparison.codeB || ''}
                  options={{ readOnly: true, renderSideBySide: true, minimap: { enabled: false } }}
                />
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
                <CodePane
                  studentName={pair.studentA}
                  submissionId={pair.submissionAId}
                  language={comparison.languageA || pair.language}
                  code={comparison.codeA}
                  matchedLines={comparison.matchedLinesA}
                  highlightMatches={highlightMatches}
                />
                <CodePane
                  studentName={pair.studentB}
                  submissionId={pair.submissionBId}
                  language={comparison.languageB || pair.language}
                  code={comparison.codeB}
                  matchedLines={comparison.matchedLinesB}
                  highlightMatches={highlightMatches}
                />
              </div>
            )}

            <form
              onSubmit={handleSaveReview}
              className="flex flex-col gap-3 rounded-xl border border-border-subtle bg-surface p-3.5 sm:flex-row sm:items-end"
            >
              <div className="sm:w-44">
                <label className="mb-1 block text-xs font-medium text-text-secondary">
                  Review Decision
                </label>
                <DarkSelect
                  value={reviewStatus}
                  onChange={setReviewStatus}
                  ariaLabel="Review Decision"
                  className="w-full"
                  buttonClassName="h-9 w-full"
                  options={[
                    { value: 'PENDING', label: 'PENDING' },
                    { value: 'CONFIRMED', label: 'CONFIRMED' },
                    { value: 'DISMISSED', label: 'DISMISSED' },
                  ]}
                />
              </div>

              <div className="flex-1">
                <label className="mb-1 block text-xs font-medium text-text-secondary">
                  Instructor Notes
                </label>
                <input
                  type="text"
                  value={reviewNotes}
                  onChange={(e) => setReviewNotes(e.target.value)}
                  placeholder="Document rationale or academic integrity action..."
                  className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-3 text-xs text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
                />
              </div>

              <button
                type="submit"
                disabled={savingReview}
                className="inline-flex h-9 items-center gap-1.5 rounded-lg bg-accent px-4 text-xs font-semibold text-white hover:bg-accent-hover disabled:opacity-60"
              >
                {savingReview ? <Save className="h-3.5 w-3.5" /> : <CheckCircle2 className="h-3.5 w-3.5" />}
                <span>{savingReview ? 'Saving...' : 'Save Review'}</span>
              </button>
            </form>
          </>
        ) : null}
      </CardBody>
    </Card>
  );
}
