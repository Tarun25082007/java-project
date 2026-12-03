import { ArrowRight, CheckCircle2, CircleDot, Clock, Cpu } from 'lucide-react';
import { Link } from 'react-router-dom';
import DifficultyBadge from './DifficultyBadge';
import ProblemCard from './ProblemCard';
import ProblemTypeBadge from './ProblemTypeBadge';

function StatusIcon({ status }) {
  if (status === 'SOLVED') {
    return (
      <span title="Solved" className="inline-flex text-success">
        <CheckCircle2 className="h-4 w-4" aria-label="Solved" />
      </span>
    );
  }
  if (status === 'ATTEMPTED') {
    return (
      <span title="Attempted" className="inline-flex text-warning">
        <CircleDot className="h-4 w-4" aria-label="Attempted" />
      </span>
    );
  }
  return <span className="inline-block h-4 w-4" aria-hidden="true" />;
}

export default function ProblemsTable({ problems }) {
  return (
    <>
      <div className="grid grid-cols-1 gap-3 md:hidden">
        {problems.map((problem) => (
          <ProblemCard key={problem.id} problem={problem} />
        ))}
      </div>

      <div className="hidden overflow-hidden rounded-xl border border-border-subtle bg-card md:block">
        <div className="overflow-x-auto">
          <table className="w-full border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-border-subtle bg-surface/80 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                <th scope="col" className="w-14 px-4 py-3.5 text-center">
                  Status
                </th>
                <th scope="col" className="w-16 px-4 py-3.5">
                  ID
                </th>
                <th scope="col" className="px-4 py-3.5">
                  Title &amp; Tags
                </th>
                <th scope="col" className="w-28 px-4 py-3.5">
                  Difficulty
                </th>
                <th scope="col" className="w-28 px-4 py-3.5">
                  Acceptance
                </th>
                <th scope="col" className="w-32 px-4 py-3.5">
                  Limits
                </th>
                <th scope="col" className="w-36 px-4 py-3.5 text-right">
                  Action
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border-subtle">
              {problems.map((problem) => (
                <tr key={problem.id} className="transition-colors hover:bg-card-hover/70">
                  <td className="px-4 py-4 text-center">
                    <StatusIcon status={problem.userStatus} />
                  </td>
                  <td className="px-4 py-4 font-mono text-xs text-text-muted tabular-nums">
                    #{problem.id}
                  </td>
                  <td className="px-4 py-4">
                    <div className="flex flex-wrap items-center gap-2">
                      <Link
                        to={`/workspace/${problem.id}`}
                        className="font-medium text-text-primary transition-colors hover:text-accent"
                      >
                        {problem.title}
                      </Link>
                      <ProblemTypeBadge problemType={problem.problemType} />
                    </div>
                    {Array.isArray(problem.tags) && problem.tags.length > 0 ? (
                      <div className="mt-1 flex flex-wrap gap-1">
                        {problem.tags.slice(0, 4).map((tag) => (
                          <span
                            key={tag}
                            className="rounded-full border border-border-subtle bg-surface px-2 py-0.5 text-[10px] text-text-secondary"
                          >
                            {tag}
                          </span>
                        ))}
                      </div>
                    ) : null}
                  </td>
                  <td className="px-4 py-4">
                    <DifficultyBadge difficulty={problem.difficulty} />
                  </td>
                  <td className="px-4 py-4 font-mono text-xs text-text-secondary tabular-nums">
                    {problem.totalSubmissions > 0
                      ? `${Number(problem.acceptanceRate ?? 0).toFixed(1)}%`
                      : '—'}
                  </td>
                  <td className="px-4 py-4 text-[11px] text-text-secondary tabular-nums">
                    <div className="flex flex-col gap-0.5">
                      <span className="inline-flex items-center gap-1">
                        <Clock className="h-3 w-3 text-text-muted" aria-hidden="true" />
                        {problem.timeLimitMs} ms
                      </span>
                      <span className="inline-flex items-center gap-1">
                        <Cpu className="h-3 w-3 text-text-muted" aria-hidden="true" />
                        {problem.memoryLimitMb} MB
                      </span>
                    </div>
                  </td>
                  <td className="px-4 py-4 text-right">
                    <Link
                      to={`/workspace/${problem.id}`}
                      className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3 py-1.5 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
                    >
                      <span>Solve</span>
                      <ArrowRight className="h-3.5 w-3.5" aria-hidden="true" />
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
