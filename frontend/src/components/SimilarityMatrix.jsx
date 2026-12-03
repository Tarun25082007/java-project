import { Grid3X3 } from 'lucide-react';
import { useMemo } from 'react';
import { getSimilarityLevel } from '../utils/similarity';
import { Card, CardBody, CardHeader, CardTitle } from './Card';

export default function SimilarityMatrix({
  pairs,
  threshold = 0,
  selectedPair,
  onSelectPair,
}) {
  const { submissions, lookup } = useMemo(() => {
    const nodeMap = new Map();
    const pairMap = new Map();

    for (const pair of pairs) {
      if (!nodeMap.has(pair.submissionAId)) {
        nodeMap.set(pair.submissionAId, {
          id: pair.submissionAId,
          student: pair.studentA,
        });
      }
      if (!nodeMap.has(pair.submissionBId)) {
        nodeMap.set(pair.submissionBId, {
          id: pair.submissionBId,
          student: pair.studentB,
        });
      }

      const keyAB = `${pair.submissionAId}-${pair.submissionBId}`;
      const keyBA = `${pair.submissionBId}-${pair.submissionAId}`;
      pairMap.set(keyAB, pair);
      pairMap.set(keyBA, {
        ...pair,
        submissionAId: pair.submissionBId,
        submissionBId: pair.submissionAId,
        studentA: pair.studentB,
        studentB: pair.studentA,
        telemetryA: pair.telemetryB,
        telemetryB: pair.telemetryA,
      });
    }

    const sortedNodes = Array.from(nodeMap.values()).sort((a, b) => a.id - b.id);
    return { submissions: sortedNodes, lookup: pairMap };
  }, [pairs]);

  const isCellSelected = (rowId, colId) =>
    selectedPair &&
    ((selectedPair.submissionAId === rowId && selectedPair.submissionBId === colId) ||
      (selectedPair.submissionAId === colId && selectedPair.submissionBId === rowId));

  if (submissions.length < 2) {
    return null;
  }

  return (
    <Card>
      <CardHeader className="flex-wrap">
        <CardTitle className="flex items-center gap-2">
          <Grid3X3 className="h-4 w-4 text-accent" aria-hidden="true" />
          <span>Submission Similarity Matrix</span>
        </CardTitle>

        <div className="flex flex-wrap items-center gap-3 text-[11px] text-text-secondary">
          <span className="inline-flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-sm bg-success" aria-hidden="true" />
            Low (&lt;50%)
          </span>
          <span className="inline-flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-sm bg-warning" aria-hidden="true" />
            Moderate (50–74%)
          </span>
          <span className="inline-flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-sm bg-danger" aria-hidden="true" />
            High (75%+)
          </span>
        </div>
      </CardHeader>

      <CardBody className="space-y-3">
        <p className="text-xs text-text-secondary">
          Click any colored cell to inspect that submission pair side-by-side. Cells below the {threshold}% threshold are dimmed.
        </p>

        <div className="overflow-x-auto rounded-lg border border-border-subtle bg-surface">
          <table className="w-max min-w-full border-collapse text-center text-xs">
            <thead>
              <tr className="border-b border-border-subtle bg-canvas/70">
                <th
                  scope="col"
                  className="sticky left-0 z-10 border-r border-border-subtle bg-canvas px-3 py-2.5 text-left font-medium text-text-secondary"
                >
                  Submission
                </th>
                {submissions.map((col) => (
                  <th
                    key={`col-${col.id}`}
                    scope="col"
                    className="min-w-24 px-3 py-2.5 font-medium text-text-primary"
                  >
                    <div className="truncate">{col.student}</div>
                    <div className="font-mono text-[10px] text-text-muted">
                      #{col.id}
                    </div>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody className="divide-y divide-border-subtle">
              {submissions.map((row) => (
                <tr key={`row-${row.id}`}>
                  <th
                    scope="row"
                    className="sticky left-0 z-10 border-r border-border-subtle bg-surface px-3 py-2.5 text-left font-medium text-text-primary"
                  >
                    <div className="truncate">{row.student}</div>
                    <div className="font-mono text-[10px] text-text-muted">
                      #{row.id}
                    </div>
                  </th>

                  {submissions.map((col) => {
                    if (row.id === col.id) {
                      return (
                        <td
                          key={`cell-${row.id}-${col.id}`}
                          className="bg-canvas/50 px-2 py-2 font-mono text-[11px] text-text-muted"
                          aria-label={`${row.student} self comparison`}
                        >
                          —
                        </td>
                      );
                    }

                    const pair = lookup.get(`${row.id}-${col.id}`);
                    if (!pair) {
                      return (
                        <td
                          key={`cell-${row.id}-${col.id}`}
                          className="px-2 py-2 font-mono text-[11px] text-text-muted/60"
                          title="Not reported in pair list"
                        >
                          ·
                        </td>
                      );
                    }

                    const pct = Number(pair.similarityPercent) || 0;
                    const level = getSimilarityLevel(pct);
                    const dimmed = pct < threshold;
                    const selected = isCellSelected(row.id, col.id);

                    return (
                      <td key={`cell-${row.id}-${col.id}`} className="p-1.5">
                        <button
                          type="button"
                          onClick={() => onSelectPair(pair)}
                          aria-label={`Compare ${row.student} (#${row.id}) and ${col.student} (#${col.id}): ${pct.toFixed(1)}% similarity`}
                          aria-pressed={Boolean(selected)}
                          className={`w-full rounded-md border px-2 py-2 font-mono text-xs font-semibold tabular-nums transition-all ${
                            level.cellClass
                          } ${dimmed ? 'opacity-30 hover:opacity-80' : 'opacity-100'} ${
                            selected ? 'ring-2 ring-accent ring-offset-1 ring-offset-surface' : ''
                          }`}
                        >
                          {pct.toFixed(1)}%
                        </button>
                      </td>
                    );
                  })}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </CardBody>
    </Card>
  );
}
