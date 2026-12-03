import 'katex/dist/katex.min.css';
import { Check, Clock, Copy, Cpu, FileText, History } from 'lucide-react';
import { memo, useState } from 'react';
import ReactMarkdown from 'react-markdown';
import rehypeKatex from 'rehype-katex';
import remarkGfm from 'remark-gfm';
import remarkMath from 'remark-math';
import DifficultyBadge from './DifficultyBadge';
import ProblemTypeBadge from './ProblemTypeBadge';
import VerdictBadge from './VerdictBadge';

function CopyButton({ text, label }) {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1500);
    } catch {
      // Clipboard unavailable
    }
  };

  return (
    <button
      type="button"
      onClick={handleCopy}
      aria-label={label}
      className="inline-flex items-center gap-1 rounded border border-border-subtle bg-surface px-2 py-1 text-[11px] font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
    >
      {copied ? (
        <>
          <Check className="h-3 w-3 text-success" aria-hidden="true" />
          <span className="text-success">Copied</span>
        </>
      ) : (
        <>
          <Copy className="h-3 w-3" aria-hidden="true" />
          <span>Copy</span>
        </>
      )}
    </button>
  );
}

export default memo(function ProblemDescriptionPanel({
  problem,
  mySubmissions = [],
  loadingSubmissions = false,
  onLoadSubmissionCode,
}) {
  const [activeTab, setActiveTab] = useState('description');
  const samples = Array.isArray(problem.sampleTestCases) ? problem.sampleTestCases : [];
  const tags = Array.isArray(problem.tags) ? problem.tags : [];

  return (
    <div className="flex h-full flex-col overflow-hidden">
      <div className="flex shrink-0 items-center gap-1 border-b border-border-subtle bg-surface/60 px-4 pt-2">
        <button
          type="button"
          onClick={() => setActiveTab('description')}
          className={`inline-flex items-center gap-1.5 border-b-2 px-3 py-2 text-xs font-medium transition-colors ${
            activeTab === 'description'
              ? 'border-accent text-text-primary'
              : 'border-transparent text-text-secondary hover:text-text-primary'
          }`}
        >
          <FileText className="h-3.5 w-3.5" aria-hidden="true" />
          <span>Description</span>
        </button>
        <button
          type="button"
          onClick={() => setActiveTab('submissions')}
          className={`inline-flex items-center gap-1.5 border-b-2 px-3 py-2 text-xs font-medium transition-colors ${
            activeTab === 'submissions'
              ? 'border-accent text-text-primary'
              : 'border-transparent text-text-secondary hover:text-text-primary'
          }`}
        >
          <History className="h-3.5 w-3.5" aria-hidden="true" />
          <span>My Submissions</span>
          {mySubmissions.length > 0 ? (
            <span className="rounded-full bg-card px-1.5 py-0.5 font-mono text-[10px] text-text-secondary">
              {mySubmissions.length}
            </span>
          ) : null}
        </button>
      </div>

      {activeTab === 'submissions' ? (
        <div className="flex-1 overflow-y-auto p-4">
          {loadingSubmissions ? (
            <p className="text-xs text-text-secondary">Loading your submissions...</p>
          ) : mySubmissions.length === 0 ? (
            <p className="rounded-lg border border-border-subtle bg-surface p-4 text-xs text-text-secondary">
              You have not submitted a solution for this problem yet.
            </p>
          ) : (
            <div className="space-y-2.5">
              {mySubmissions.map((sub) => (
                <div
                  key={sub.id}
                  className="flex items-center justify-between gap-3 rounded-xl border border-border-subtle bg-surface p-3"
                >
                  <div className="min-w-0 space-y-1">
                    <div className="flex items-center gap-2">
                      <VerdictBadge verdict={sub.verdict} />
                      <span className="rounded bg-card px-1.5 py-0.5 font-mono text-[11px] text-text-secondary">
                        {sub.language}
                      </span>
                    </div>
                    <p className="text-[11px] text-text-muted tabular-nums">
                      #{sub.id} • {sub.executionTimeMs ?? 0} ms
                      {sub.totalCount ? ` • ${sub.passedCount ?? 0}/${sub.totalCount} passed` : ''}
                    </p>
                  </div>
                  {onLoadSubmissionCode ? (
                    <button
                      type="button"
                      onClick={() => onLoadSubmissionCode(sub)}
                      className="rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
                    >
                      Load Code
                    </button>
                  ) : null}
                </div>
              ))}
            </div>
          )}
        </div>
      ) : (
        <div className="flex-1 overflow-y-auto p-5">
          <div className="flex flex-wrap items-start justify-between gap-3 border-b border-border-subtle pb-4">
            <div className="min-w-0">
              <div className="flex flex-wrap items-center gap-2">
                <span className="font-mono text-xs text-text-muted tabular-nums">#{problem.id}</span>
                <DifficultyBadge difficulty={problem.difficulty} />
                <ProblemTypeBadge problemType={problem.problemType} />
                {tags.map((tag) => (
                  <span
                    key={tag}
                    className="rounded-full border border-border-subtle bg-surface px-2 py-0.5 text-[10px] font-medium text-text-secondary"
                  >
                    {tag}
                  </span>
                ))}
              </div>
              <h2 className="mt-1.5 text-lg font-bold text-text-primary">{problem.title}</h2>
            </div>

            <div className="flex flex-wrap items-center gap-2 text-xs text-text-secondary">
              <span className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-surface px-2.5 py-1.5 tabular-nums">
                <Clock className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
                <span>{problem.timeLimitMs} ms</span>
              </span>
              <span className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-surface px-2.5 py-1.5 tabular-nums">
                <Cpu className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
                <span>{problem.memoryLimitMb} MB</span>
              </span>
            </div>
          </div>

          <section className="prose prose-invert mt-5 max-w-none text-sm leading-relaxed text-text-primary/95">
            <ReactMarkdown remarkPlugins={[remarkGfm, remarkMath]} rehypePlugins={[rehypeKatex]}>
              {problem.description}
            </ReactMarkdown>
          </section>

          {problem.constraints ? (
            <section className="mt-5 rounded-xl border border-border-subtle bg-surface p-3.5">
              <h3 className="mb-2 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                Constraints
              </h3>
              <div className="prose prose-invert max-w-none text-xs text-text-secondary">
                <ReactMarkdown remarkPlugins={[remarkGfm, remarkMath]} rehypePlugins={[rehypeKatex]}>
                  {problem.constraints}
                </ReactMarkdown>
              </div>
            </section>
          ) : null}

          <section className="mt-6 space-y-3" aria-labelledby="sample-cases-heading">
            <h3
              id="sample-cases-heading"
              className="text-xs font-semibold uppercase tracking-wider text-text-secondary"
            >
              Sample Test Cases ({samples.length})
            </h3>

            {samples.length === 0 ? (
              <p className="rounded-lg border border-border-subtle bg-surface p-3 text-xs text-text-secondary">
                No sample test cases provided for this problem.
              </p>
            ) : (
              <div className="space-y-3">
                {samples.map((sample, index) => (
                  <div
                    key={sample.id ?? index}
                    className="rounded-xl border border-border-subtle bg-surface p-3.5"
                  >
                    <div className="mb-2.5 flex items-center justify-between gap-2">
                      <span className="text-xs font-semibold text-text-primary">
                        Example {index + 1}
                      </span>
                      <CopyButton
                        text={sample.input || ''}
                        label={`Copy sample ${index + 1} input`}
                      />
                    </div>

                    <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2">
                      <div>
                        <p className="mb-1 text-[11px] font-medium uppercase tracking-wide text-text-muted">
                          Input
                        </p>
                        <pre className="overflow-x-auto rounded-lg border border-border-subtle bg-canvas p-2.5 font-mono text-xs text-text-primary">
                          {sample.input}
                        </pre>
                      </div>
                      <div>
                        <p className="mb-1 text-[11px] font-medium uppercase tracking-wide text-text-muted">
                          Expected Output
                        </p>
                        <pre className="overflow-x-auto rounded-lg border border-border-subtle bg-canvas p-2.5 font-mono text-xs text-success">
                          {sample.expectedOutput}
                        </pre>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
});
