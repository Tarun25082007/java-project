import { ArrowRight, CheckCircle2, CircleDot, Clock, Cpu } from 'lucide-react';
import { Link } from 'react-router-dom';
import DifficultyBadge from './DifficultyBadge';
import ProblemTypeBadge from './ProblemTypeBadge';

export default function ProblemCard({ problem }) {
  const tags = Array.isArray(problem.tags) ? problem.tags.slice(0, 4) : [];

  return (
    <article className="rounded-xl border border-border-subtle bg-card p-4 transition-colors hover:border-border-strong hover:bg-card-hover/60">
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <div className="flex flex-wrap items-center gap-1.5">
            {problem.userStatus === 'SOLVED' ? (
              <CheckCircle2 className="h-3.5 w-3.5 text-success" aria-label="Solved" />
            ) : problem.userStatus === 'ATTEMPTED' ? (
              <CircleDot className="h-3.5 w-3.5 text-warning" aria-label="Attempted" />
            ) : null}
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
        {problem.totalSubmissions > 0 ? (
          <span className="font-mono tabular-nums">
            {Number(problem.acceptanceRate ?? 0).toFixed(1)}% AC
          </span>
        ) : null}
      </div>

      {tags.length > 0 ? (
        <div className="mt-2.5 flex flex-wrap gap-1.5">
          {tags.map((tag) => (
            <span
              key={tag}
              className="rounded border border-border-subtle bg-surface px-1.5 py-0.5 text-[10px] text-text-secondary"
            >
              {tag}
            </span>
          ))}
        </div>
      ) : null}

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
