import {
  AlertTriangle,
  CheckCircle2,
  Clock,
  RefreshCw,
  Terminal,
  XCircle,
} from 'lucide-react';
import { useState } from 'react';
import VerdictBadge from './VerdictBadge';

export default function VerdictPanel({
  submission,
  submitting = false,
  polling = false,
  error = null,
  timedOut = false,
  isMockResponse = false,
  onRetryPoll = null,
}) {
  const [selectedTestIndex, setSelectedTestIndex] = useState(0);

  if (submitting) {
    return (
      <div
        role="status"
        className="flex items-center gap-3 rounded-xl border border-accent/30 bg-accent-muted/30 p-4 text-xs text-text-primary"
      >
        <VerdictBadge verdict="PENDING" />
        <span>Sending submission to CodeJudge backend...</span>
      </div>
    );
  }

  if (error && !submission) {
    return (
      <div
        role="alert"
        className="rounded-xl border border-danger/30 bg-danger-muted/40 p-4 text-xs"
      >
        <p className="font-semibold text-danger">Submission Error</p>
        <p className="mt-1 text-text-secondary">{error}</p>
      </div>
    );
  }

  if (!submission) {
    return (
      <div className="rounded-xl border border-border-subtle bg-card/50 p-4 text-xs text-text-secondary">
        No submission yet. Click <span className="font-semibold text-text-primary">Submit</span> to evaluate your code against the backend judge.
      </div>
    );
  }

  const testCaseResults = Array.isArray(submission.testCaseResults)
    ? submission.testCaseResults
    : [];
  const passedCount = testCaseResults.filter((tc) => tc.passed).length;
  const failedCount = testCaseResults.length - passedCount;
  const safeIndex =
    selectedTestIndex < testCaseResults.length ? selectedTestIndex : 0;
  const activeTestCase = testCaseResults[safeIndex] || null;
  const hasCompileOutput =
    typeof submission.compileOutput === 'string' &&
    submission.compileOutput.trim().length > 0;

  return (
    <div className="space-y-3">
      {isMockResponse ? (
        <div
          role="status"
          className="flex items-start gap-2 rounded-lg border border-warning/30 bg-warning-muted/40 px-3 py-2 text-[11px] text-text-primary"
        >
          <AlertTriangle
            className="mt-0.5 h-3.5 w-3.5 shrink-0 text-warning"
            aria-hidden="true"
          />
          <span>
            <strong className="text-warning">Simulated Mock Response:</strong>{' '}
            Spring Boot backend is unreachable. Your source code was not compiled or executed.
          </span>
        </div>
      ) : null}

      <div className="flex flex-wrap items-center justify-between gap-3 rounded-xl border border-border-subtle bg-card p-3.5">
        <div className="flex flex-wrap items-center gap-3">
          <VerdictBadge verdict={submission.verdict} />
          <div className="text-xs text-text-secondary">
            <span className="font-mono text-text-primary">#{submission.id}</span>
            {submission.language ? (
              <span className="ml-2 rounded border border-border-subtle bg-surface px-1.5 py-0.5 font-mono text-[11px]">
                {submission.language}
              </span>
            ) : null}
            {submission.studentName ? (
              <span className="ml-2 text-text-secondary">
                by <span className="text-text-primary">{submission.studentName}</span>
              </span>
            ) : null}
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-3 text-xs tabular-nums">
          {submission.executionTimeMs != null ? (
            <span className="inline-flex items-center gap-1.5 text-text-secondary">
              <Clock className="h-3.5 w-3.5 text-text-muted" aria-hidden="true" />
              {submission.executionTimeMs} ms
            </span>
          ) : null}

          {testCaseResults.length > 0 ? (
            <div className="flex items-center gap-2">
              <span className="inline-flex items-center gap-1 text-success">
                <CheckCircle2 className="h-3.5 w-3.5" aria-hidden="true" />
                {passedCount} passed
              </span>
              {failedCount > 0 ? (
                <span className="inline-flex items-center gap-1 text-danger">
                  <XCircle className="h-3.5 w-3.5" aria-hidden="true" />
                  {failedCount} failed
                </span>
              ) : null}
            </div>
          ) : null}
        </div>
      </div>

      {polling ? (
        <p className="text-xs text-accent">
          Judging in progress... polling backend for final verdict.
        </p>
      ) : null}

      {timedOut ? (
        <div
          role="status"
          className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-warning/30 bg-warning-muted/40 px-3 py-2 text-xs"
        >
          <span className="text-text-primary">
            Verdict is still <strong className="text-warning">PENDING</strong> after polling timeout.
          </span>
          {onRetryPoll ? (
            <button
              type="button"
              onClick={onRetryPoll}
              className="inline-flex items-center gap-1.5 rounded-md border border-warning/40 bg-card px-2.5 py-1 font-medium text-text-primary hover:bg-card-hover"
            >
              <RefreshCw className="h-3 w-3" aria-hidden="true" />
              Check Status
            </button>
          ) : null}
        </div>
      ) : null}

      {error ? (
        <div
          role="alert"
          className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-danger/30 bg-danger-muted/40 px-3 py-2 text-xs"
        >
          <span className="text-text-primary">{error}</span>
          {onRetryPoll ? (
            <button
              type="button"
              onClick={onRetryPoll}
              className="inline-flex items-center gap-1.5 rounded-md border border-border-strong bg-card px-2.5 py-1 font-medium text-text-primary hover:bg-card-hover"
            >
              <RefreshCw className="h-3 w-3" aria-hidden="true" />
              Retry Poll
            </button>
          ) : null}
        </div>
      ) : null}

      {hasCompileOutput ? (
        <div className="space-y-1.5">
          <p className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-warning">
            <Terminal className="h-3.5 w-3.5" aria-hidden="true" />
            Compilation / Diagnostic Output
          </p>
          <pre className="max-h-40 overflow-auto rounded-lg border border-warning/30 bg-canvas p-3 font-mono text-xs text-warning">
            {submission.compileOutput}
          </pre>
        </div>
      ) : null}

      {testCaseResults.length > 0 ? (
        <div className="space-y-2.5">
          <div className="flex flex-wrap items-center gap-1.5">
            {testCaseResults.map((tc, index) => (
              <button
                key={tc.testCaseId ?? index}
                type="button"
                onClick={() => setSelectedTestIndex(index)}
                className={`inline-flex items-center gap-1.5 rounded-md border px-2.5 py-1 text-xs font-medium transition-colors ${
                  safeIndex === index
                    ? 'border-accent bg-accent-muted text-text-primary'
                    : 'border-border-subtle bg-card text-text-secondary hover:text-text-primary'
                }`}
              >
                {tc.passed ? (
                  <CheckCircle2 className="h-3 w-3 text-success" aria-hidden="true" />
                ) : (
                  <XCircle className="h-3 w-3 text-danger" aria-hidden="true" />
                )}
                <span>Test #{index + 1}</span>
              </button>
            ))}
          </div>

          {activeTestCase ? (
            <div className="space-y-2.5 rounded-xl border border-border-subtle bg-card/70 p-3">
              <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                <div className="flex items-center gap-2">
                  <span className="font-mono text-text-muted">
                    Case ID #{activeTestCase.testCaseId ?? safeIndex + 1}
                  </span>
                  <VerdictBadge verdict={activeTestCase.verdict} />
                </div>
                {activeTestCase.executionTimeMs != null ? (
                  <span className="font-mono text-text-secondary tabular-nums">
                    {activeTestCase.executionTimeMs} ms
                  </span>
                ) : null}
              </div>

              <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2">
                <div>
                  <p className="mb-1 text-[11px] font-medium uppercase tracking-wide text-text-muted">
                    Actual Output
                  </p>
                  <pre
                    className={`overflow-x-auto rounded-lg border bg-canvas p-2.5 font-mono text-xs ${
                      activeTestCase.passed
                        ? 'border-border-subtle text-text-primary'
                        : 'border-danger/30 text-danger'
                    }`}
                  >
                    {activeTestCase.actualOutput ?? '(empty)'}
                  </pre>
                </div>
                <div>
                  <p className="mb-1 text-[11px] font-medium uppercase tracking-wide text-text-muted">
                    Expected Output
                  </p>
                  <pre className="overflow-x-auto rounded-lg border border-border-subtle bg-canvas p-2.5 font-mono text-xs text-success">
                    {activeTestCase.expectedOutput ?? '(empty)'}
                  </pre>
                </div>
              </div>
            </div>
          ) : null}
        </div>
      ) : null}
    </div>
  );
}
