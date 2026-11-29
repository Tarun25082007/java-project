import { Eye } from 'lucide-react';
import { getSimilarityLevel } from '../utils/similarity';
import SimilarityBadge from './SimilarityBadge';

export default function FlaggedPairsTable({
  pairs,
  selectedPair,
  onSelectPair,
}) {
  const isPairSelected = (pair) =>
    selectedPair &&
    selectedPair.submissionAId === pair.submissionAId &&
    selectedPair.submissionBId === pair.submissionBId;

  return (
    <>
      {/* Mobile cards */}
      <div className="grid grid-cols-1 gap-3 md:hidden">
        {pairs.map((pair) => {
          const selected = isPairSelected(pair);
          const level = getSimilarityLevel(pair.similarityPercent);
          return (
            <div
              key={`${pair.submissionAId}-${pair.submissionBId}`}
              className={`rounded-xl border p-4 transition-colors ${
                selected
                  ? 'border-accent bg-accent-muted/20'
                  : 'border-border-subtle bg-card'
              }`}
            >
              <div className="flex items-start justify-between gap-3">
                <div className="space-y-1 text-xs">
                  <p className="font-semibold text-text-primary">
                    {pair.studentA} <span className="text-text-muted">vs</span>{' '}
                    {pair.studentB}
                  </p>
                  <p className="font-mono text-text-secondary">
                    #{pair.submissionAId} ↔ #{pair.submissionBId}
                  </p>
                </div>
                <SimilarityBadge similarityPercent={pair.similarityPercent} />
              </div>

              <div className="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-surface">
                <div
                  className={`h-full rounded-full ${level.barClass}`}
                  style={{ width: `${Math.min(100, Math.max(0, pair.similarityPercent))}%` }}
                />
              </div>

              <button
                type="button"
                onClick={() => onSelectPair(pair)}
                className="mt-3 inline-flex w-full items-center justify-center gap-1.5 rounded-lg border border-border-strong bg-surface px-3 py-1.5 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
              >
                <Eye className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
                <span>{selected ? 'Selected Pair' : 'Inspect Pair'}</span>
              </button>
            </div>
          );
        })}
      </div>

      {/* Desktop table */}
      <div className="hidden overflow-hidden rounded-xl border border-border-subtle bg-card md:block">
        <div className="overflow-x-auto">
          <table className="w-full border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-border-subtle bg-surface/80 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                <th scope="col" className="px-5 py-3.5">
                  Submission A
                </th>
                <th scope="col" className="px-5 py-3.5">
                  Student A
                </th>
                <th scope="col" className="px-5 py-3.5">
                  Submission B
                </th>
                <th scope="col" className="px-5 py-3.5">
                  Student B
                </th>
                <th scope="col" className="px-5 py-3.5">
                  Similarity
                </th>
                <th scope="col" className="px-5 py-3.5 text-right">
                  Action
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border-subtle">
              {pairs.map((pair) => {
                const selected = isPairSelected(pair);
                const level = getSimilarityLevel(pair.similarityPercent);
                return (
                  <tr
                    key={`${pair.submissionAId}-${pair.submissionBId}`}
                    className={`transition-colors ${
                      selected ? 'bg-accent-muted/20' : 'hover:bg-card-hover/60'
                    }`}
                  >
                    <td className="px-5 py-4 font-mono text-xs text-text-secondary tabular-nums">
                      #{pair.submissionAId}
                    </td>
                    <td className="px-5 py-4 font-medium text-text-primary">
                      {pair.studentA}
                    </td>
                    <td className="px-5 py-4 font-mono text-xs text-text-secondary tabular-nums">
                      #{pair.submissionBId}
                    </td>
                    <td className="px-5 py-4 font-medium text-text-primary">
                      {pair.studentB}
                    </td>
                    <td className="px-5 py-4">
                      <div className="flex items-center gap-3">
                        <SimilarityBadge similarityPercent={pair.similarityPercent} />
                        <div className="hidden h-1.5 w-20 overflow-hidden rounded-full bg-surface xl:block">
                          <div
                            className={`h-full rounded-full ${level.barClass}`}
                            style={{
                              width: `${Math.min(100, Math.max(0, pair.similarityPercent))}%`,
                            }}
                          />
                        </div>
                      </div>
                    </td>
                    <td className="px-5 py-4 text-right">
                      <button
                        type="button"
                        onClick={() => onSelectPair(pair)}
                        className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-medium transition-colors ${
                          selected
                            ? 'bg-accent text-white'
                            : 'border border-border-strong bg-surface text-text-primary hover:bg-card-hover'
                        }`}
                      >
                        <Eye className="h-3.5 w-3.5" aria-hidden="true" />
                        <span>{selected ? 'Selected' : 'Inspect Pair'}</span>
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
