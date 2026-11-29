import { ArrowRight, Clock, Cpu } from 'lucide-react';
import { Link } from 'react-router-dom';
import DifficultyBadge from './DifficultyBadge';
import ProblemCard from './ProblemCard';

export default function ProblemsTable({ problems }) {
  return (
    <>
      {/* Mobile / small viewport card list */}
      <div className="grid grid-cols-1 gap-3 md:hidden">
        {problems.map((problem) => (
          <ProblemCard key={problem.id} problem={problem} />
        ))}
      </div>

      {/* Desktop / tablet table */}
      <div className="hidden overflow-hidden rounded-xl border border-border-subtle bg-card md:block">
        <div className="overflow-x-auto">
          <table className="w-full border-collapse text-left text-sm">
            <thead>
              <tr className="border-b border-border-subtle bg-surface/80 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                <th scope="col" className="w-20 px-5 py-3.5">
                  ID
                </th>
                <th scope="col" className="px-5 py-3.5">
                  Title
                </th>
                <th scope="col" className="w-36 px-5 py-3.5">
                  Difficulty
                </th>
                <th scope="col" className="w-36 px-5 py-3.5">
                  Time Limit
                </th>
                <th scope="col" className="w-36 px-5 py-3.5">
                  Memory Limit
                </th>
                <th scope="col" className="w-40 px-5 py-3.5 text-right">
                  Action
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border-subtle">
              {problems.map((problem) => (
                <tr
                  key={problem.id}
                  className="transition-colors hover:bg-card-hover/70"
                >
                  <td className="px-5 py-4 font-mono text-xs text-text-muted tabular-nums">
                    #{problem.id}
                  </td>
                  <td className="px-5 py-4 font-medium text-text-primary">
                    <Link
                      to={`/workspace/${problem.id}`}
                      className="transition-colors hover:text-accent"
                    >
                      {problem.title}
                    </Link>
                  </td>
                  <td className="px-5 py-4">
                    <DifficultyBadge difficulty={problem.difficulty} />
                  </td>
                  <td className="px-5 py-4 text-xs text-text-secondary tabular-nums">
                    <span className="inline-flex items-center gap-1.5">
                      <Clock className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
                      {problem.timeLimitMs} ms
                    </span>
                  </td>
                  <td className="px-5 py-4 text-xs text-text-secondary tabular-nums">
                    <span className="inline-flex items-center gap-1.5">
                      <Cpu className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
                      {problem.memoryLimitMb} MB
                    </span>
                  </td>
                  <td className="px-5 py-4 text-right">
                    <Link
                      to={`/workspace/${problem.id}`}
                      className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3 py-1.5 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
                    >
                      <span>Open Problem</span>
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
