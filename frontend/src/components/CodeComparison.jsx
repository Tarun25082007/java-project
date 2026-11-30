import { DiffEditor } from '@monaco-editor/react';
import { CheckCircle2, Code2, Eye, EyeOff, Save } from 'lucide-react';
import { useEffect, useState } from 'react';
import { toast } from 'sonner';
import { getMockCodeComparison } from '../data/mockPlagiarism';
import { getPlagiarismComparison, updatePlagiarismReview } from '../services/api';
import { getLanguageConfig } from '../utils/codeTemplates';
import { Card, CardBody, CardHeader, CardTitle } from './Card';
import SimilarityBadge from './SimilarityBadge';
import { LoadingSkeleton } from './StatusState';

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

export default function CodeComparison({
  problemId,
  pair,
  isMockReport = false,
  onReviewUpdated,
}) {
  const [highlightMatches, setHighlightMatches] = useState(true);
  const [viewMode, setViewMode] = useState('matched'); // 'matched' | 'diff'
  const [comparison, setComparison] = useState(null);
  const [loading, setLoading] = useState(false);
  const [reviewStatus, setReviewStatus] = useState('PENDING');
  const [reviewNotes, setReviewNotes] = useState('');
  const [savingReview, setSavingReview] = useState(false);

  useEffect(() => {
    if (!pair) return;
    if (isMockReport) {
      const mock = getMockCodeComparison(pair.submissionAId, pair.submissionBId);
      setComparison(mock);
      setReviewStatus(pair.reviewStatus || 'PENDING');
      setReviewNotes(pair.reviewNotes || '');
      return;
    }

    const controller = new AbortController();
    setLoading(true);
    getPlagiarismComparison(problemId, pair.submissionAId, pair.submissionBId, {
      signal: controller.signal,
    })
      .then((data) => {
        if (controller.signal.aborted) return;
        setComparison(data);
        setReviewStatus(data.reviewStatus || 'PENDING');
        setReviewNotes(data.reviewNotes || '');
      })
      .catch((err) => {
        if (err?.name !== 'AbortError') {
          toast.error(err?.message || 'Failed to load code comparison');
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false);
      });

    return () => controller.abort();
  }, [problemId, pair, isMockReport]);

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
      toast.success(`Review saved as ${updated.status}`);
      onReviewUpdated?.(pair.submissionAId, pair.submissionBId, updated.status, updated.notes);
    } catch (err) {
      toast.error(err?.message || 'Failed to save review');
    } finally {
      setSavingReview(false);
    }
  };

  const matchedCount = comparison?.matchedLinesA?.length || pair.matchedLineCount || 0;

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

            {viewMode === 'diff' ? (
              <div className="h-96 overflow-hidden rounded-xl border border-border-subtle">
                <DiffEditor
                  height="100%"
                  theme="vs-dark"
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
                <select
                  value={reviewStatus}
                  onChange={(e) => setReviewStatus(e.target.value)}
                  className="h-9 w-full rounded-lg border border-border-subtle bg-canvas px-2.5 text-xs text-text-primary"
                >
                  <option value="PENDING">PENDING</option>
                  <option value="CONFIRMED">CONFIRMED</option>
                  <option value="DISMISSED">DISMISSED</option>
                </select>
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
