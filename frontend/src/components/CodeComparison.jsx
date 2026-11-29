import { AlertTriangle, Code2, Eye, EyeOff, Info } from 'lucide-react';
import { useState } from 'react';
import { getMockCodeComparison } from '../data/mockPlagiarism';
import { Card, CardBody, CardHeader, CardTitle } from './Card';
import SimilarityBadge from './SimilarityBadge';

function CodePane({
  studentName,
  submissionId,
  language,
  code,
  matchedLines,
  highlightMatches,
}) {
  const lines = code.split('\n');
  const matchedSet = new Set(matchedLines);

  return (
    <div className="flex min-w-0 flex-col overflow-hidden rounded-xl border border-border-subtle bg-canvas">
      <div className="flex items-center justify-between gap-2 border-b border-border-subtle bg-surface px-3.5 py-2.5">
        <div className="min-w-0">
          <p className="truncate text-xs font-semibold text-text-primary">
            {studentName}
          </p>
          <p className="font-mono text-[11px] text-text-secondary">
            Submission #{submissionId}
          </p>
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

export default function CodeComparison({ pair, isMockReport = false }) {
  const [highlightMatches, setHighlightMatches] = useState(true);

  if (!pair) {
    return null;
  }

  const comparison = isMockReport
    ? getMockCodeComparison(pair.submissionAId, pair.submissionBId)
    : null;

  const matchedCount = comparison?.matchedLinesA?.length || 0;

  return (
    <Card>
      <CardHeader className="flex-wrap">
        <div className="flex flex-wrap items-center gap-3">
          <CardTitle className="flex items-center gap-2">
            <Code2 className="h-4 w-4 text-accent" aria-hidden="true" />
            <span>
              Side-by-Side Code Comparison — {pair.studentA} (#{pair.submissionAId}) vs{' '}
              {pair.studentB} (#{pair.submissionBId})
            </span>
          </CardTitle>
          <SimilarityBadge similarityPercent={pair.similarityPercent} />
        </div>

        {comparison ? (
          <button
            type="button"
            onClick={() => setHighlightMatches((prev) => !prev)}
            aria-pressed={highlightMatches}
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-surface px-3 py-1.5 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
          >
            {highlightMatches ? (
              <Eye className="h-3.5 w-3.5 text-warning" aria-hidden="true" />
            ) : (
              <EyeOff className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
            )}
            <span>
              {highlightMatches ? 'Highlighting Matches' : 'Highlights Hidden'} ({matchedCount})
            </span>
          </button>
        ) : null}
      </CardHeader>

      <CardBody className="space-y-4">
        {comparison ? (
          <>
            <div
              role="status"
              className="flex items-start gap-2.5 rounded-lg border border-warning/30 bg-warning-muted/35 px-3.5 py-2.5 text-xs text-text-secondary"
            >
              <AlertTriangle
                className="mt-0.5 h-4 w-4 shrink-0 text-warning"
                aria-hidden="true"
              />
              <p>
                <strong className="text-warning">Mock Comparison Preview:</strong>{' '}
                Sample source code and highlighted matching lines are displayed for UI review because{' '}
                <code className="font-mono text-[11px] text-text-primary">
                  GET /api/problems/&#123;id&#125;/plagiarism
                </code>{' '}
                currently returns pair IDs, student names, and similarity percentage only.
              </p>
            </div>

            <div className="grid grid-cols-1 gap-4 xl:grid-cols-2">
              <CodePane
                studentName={pair.studentA}
                submissionId={pair.submissionAId}
                language={comparison.languageA}
                code={comparison.codeA}
                matchedLines={comparison.matchedLinesA}
                highlightMatches={highlightMatches}
              />
              <CodePane
                studentName={pair.studentB}
                submissionId={pair.submissionBId}
                language={comparison.languageB}
                code={comparison.codeB}
                matchedLines={comparison.matchedLinesB}
                highlightMatches={highlightMatches}
              />
            </div>
          </>
        ) : (
          <div className="rounded-xl border border-border-subtle bg-surface p-5 text-xs text-text-secondary">
            <div className="flex items-start gap-2.5">
              <Info className="mt-0.5 h-4 w-4 shrink-0 text-accent" aria-hidden="true" />
              <div className="space-y-1.5">
                <p className="font-semibold text-text-primary">
                  Source Code Comparison Not Provided by Current Backend Contract
                </p>
                <p>
                  {isMockReport
                    ? `No sample source snippet is configured for mock pair #${pair.submissionAId} vs #${pair.submissionBId}.`
                    : `The live API returned submission #${pair.submissionAId} (${pair.studentA}) and #${pair.submissionBId} (${pair.studentB}) with ${Number(pair.similarityPercent).toFixed(1)}% similarity, but does not expose source code or matched line ranges in PlagiarismPairResponse.`}
                </p>
              </div>
            </div>
          </div>
        )}
      </CardBody>
    </Card>
  );
}
