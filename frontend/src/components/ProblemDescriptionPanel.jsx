import { Check, Clock, Copy, Cpu, FileText } from 'lucide-react';
import { useState } from 'react';
import DifficultyBadge from './DifficultyBadge';

function CopyButton({ text, label }) {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1500);
    } catch {
      // Clipboard unavailable in restricted browser context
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

export default function ProblemDescriptionPanel({ problem }) {
  const samples = Array.isArray(problem.sampleTestCases) ? problem.sampleTestCases : [];

  return (
    <div className="flex h-full flex-col overflow-y-auto p-5">
      <div className="flex flex-wrap items-start justify-between gap-3 border-b border-border-subtle pb-4">
        <div className="min-w-0">
          <div className="flex items-center gap-2">
            <span className="font-mono text-xs text-text-muted tabular-nums">
              #{problem.id}
            </span>
            <DifficultyBadge difficulty={problem.difficulty} />
          </div>
          <h2 className="mt-1.5 text-lg font-bold text-text-primary">
            {problem.title}
          </h2>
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

      <section className="mt-5 space-y-2" aria-labelledby="problem-statement-heading">
        <h3
          id="problem-statement-heading"
          className="flex items-center gap-1.5 text-xs font-semibold uppercase tracking-wider text-text-secondary"
        >
          <FileText className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
          Problem Statement
        </h3>
        <div className="whitespace-pre-line text-sm leading-relaxed text-text-primary/95">
          {problem.description}
        </div>
      </section>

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
  );
}
