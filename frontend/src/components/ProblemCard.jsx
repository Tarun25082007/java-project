import { ArrowRight, Clock, Cpu } from 'lucide-react';
import { Link } from 'react-router-dom';
import DifficultyBadge from './DifficultyBadge';
import ProblemTypeBadge from './ProblemTypeBadge';

export default function ProblemCard({ problem }) {
  return (
    <article className="rounded-xl border border-border-subtle bg-card p-4 transition-colors hover:border-border-strong hover:bg-card-hover/60">
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <div className="flex flex-wrap items-center gap-1.5">
            <span className="font-mono text-xs text-text-muted">#{problem.id}</span>
            <ProblemTypeBadge problemType={problem.problemType} />
          </div>
          <h3 className="mt-0.5 truncate text-sm font-semibold text-text-primary">
            {problem.title}
          </h3>
        </div>
        <DifficultyBadge difficulty={problem.difficulty} />
      </div>

      <div className="mt-3 flex flex-wrap items-center gap-4 text-xs text-text-secondary">
        <span className="inline-flex items-center gap-1.5 tabular-nums">
          <Clock className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
          {problem.timeLimitMs} ms
        </span>
        <span className="inline-flex items-center gap-1.5 tabular-nums">
          <Cpu className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
          {problem.memoryLimitMb} MB
        </span>
      </div>

      <div className="mt-4">
        <Link
          to={`/workspace/${problem.id}`}
          className="inline-flex w-full items-center justify-center gap-2 rounded-lg bg-accent px-3.5 py-2 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
        >
          <span>Open Problem</span>
          <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
        </Link>
      </div>
    </article>
  );
}
