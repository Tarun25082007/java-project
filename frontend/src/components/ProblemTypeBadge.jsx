import { Bug, Puzzle } from 'lucide-react';

export default function ProblemTypeBadge({ problemType }) {
  const type = String(problemType || 'STANDARD').toUpperCase();
  if (type === 'DEBUGGING') {
    return (
      <span className="inline-flex items-center gap-1 rounded-full border border-warning/30 bg-warning-muted/60 px-2 py-0.5 text-[10px] font-semibold text-warning">
        <Bug className="h-3 w-3" aria-hidden="true" />
        <span>Debug Lab</span>
      </span>
    );
  }
  if (type === 'PARTIAL') {
    return (
      <span className="inline-flex items-center gap-1 rounded-full border border-accent/30 bg-accent-muted px-2 py-0.5 text-[10px] font-semibold text-accent">
        <Puzzle className="h-3 w-3" aria-hidden="true" />
        <span>Partial Impl</span>
      </span>
    );
  }
  return null;
}
