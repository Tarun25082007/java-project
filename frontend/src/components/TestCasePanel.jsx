import { ChevronDown, ChevronUp, Info, ShieldCheck, Terminal } from 'lucide-react';
import { useState } from 'react';
import VerdictBadge from './VerdictBadge';
import VerdictPanel from './VerdictPanel';

export default function TestCasePanel({
  sampleTestCases = [],
  activeTab,
  onTabChange,
  statusNotice,
  expanded,
  onToggleExpand,
  submissionState,
}) {
  const [selectedCaseIndex, setSelectedCaseIndex] = useState(0);

  const safeIndex =
    selectedCaseIndex < sampleTestCases.length ? selectedCaseIndex : 0;
  const activeSample = sampleTestCases[safeIndex] || null;

  return (
    <div className="flex flex-col border-t border-border-subtle bg-surface">
      <div className="flex items-center justify-between gap-2 border-b border-border-subtle px-3 py-2">
        <div
          className="flex flex-wrap items-center gap-1"
          role="tablist"
          aria-label="Workspace output tabs"
        >
          <button
            type="button"
            role="tab"
            aria-selected={activeTab === 'samples'}
            onClick={() => onTabChange('samples')}
            className={`rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              activeTab === 'samples'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            Sample Cases ({sampleTestCases.length})
          </button>

          <button
            type="button"
            role="tab"
            aria-selected={activeTab === 'verdict'}
            onClick={() => onTabChange('verdict')}
            className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              activeTab === 'verdict'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <ShieldCheck className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
            <span>Submission Result</span>
            {submissionState?.submission?.verdict ? (
              <VerdictBadge verdict={submissionState.submission.verdict} />
            ) : null}
          </button>

          <button
            type="button"
            role="tab"
            aria-selected={activeTab === 'console'}
            onClick={() => onTabChange('console')}
            className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              activeTab === 'console'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <Terminal className="h-3.5 w-3.5" aria-hidden="true" />
            <span>Execution Info</span>
          </button>
        </div>

        <button
          type="button"
          onClick={onToggleExpand}
          aria-label={expanded ? 'Collapse bottom panel' : 'Expand bottom panel'}
          className="inline-flex shrink-0 items-center gap-1 rounded px-2 py-1 text-[11px] font-medium text-text-secondary hover:bg-card hover:text-text-primary"
        >
          {expanded ? (
            <>
              <ChevronDown className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Compact</span>
            </>
          ) : (
            <>
              <ChevronUp className="h-3.5 w-3.5" aria-hidden="true" />
              <span>Expand</span>
            </>
          )}
        </button>
      </div>

      <div
        className={`overflow-y-auto p-3 ${expanded ? 'h-56 sm:h-72' : 'h-36 sm:h-48'}`}
        role="tabpanel"
      >
        {activeTab === 'samples' ? (
          sampleTestCases.length === 0 ? (
            <p className="text-xs text-text-secondary">
              No sample test cases available for this problem.
            </p>
          ) : (
            <div className="space-y-3">
              <div className="flex flex-wrap items-center gap-1.5">
                {sampleTestCases.map((tc, index) => (
                  <button
                    key={tc.id ?? index}
                    type="button"
                    onClick={() => setSelectedCaseIndex(index)}
                    className={`rounded-md border px-2.5 py-1 text-xs font-medium transition-colors ${
                      safeIndex === index
                        ? 'border-accent/40 bg-accent-muted text-accent'
                        : 'border-border-subtle bg-card text-text-secondary hover:text-text-primary'
                    }`}
                  >
                    Case {index + 1}
                  </button>
                ))}
              </div>

              {activeSample ? (
                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                  <div>
                    <p className="mb-1 text-[11px] font-medium uppercase tracking-wide text-text-muted">
                      Sample Input
                    </p>
                    <pre className="overflow-x-auto rounded-lg border border-border-subtle bg-canvas p-2.5 font-mono text-xs text-text-primary">
                      {activeSample.input}
                    </pre>
                  </div>
                  <div>
                    <p className="mb-1 text-[11px] font-medium uppercase tracking-wide text-text-muted">
                      Expected Output
                    </p>
                    <pre className="overflow-x-auto rounded-lg border border-border-subtle bg-canvas p-2.5 font-mono text-xs text-success">
                      {activeSample.expectedOutput}
                    </pre>
                  </div>
                </div>
              ) : null}
            </div>
          )
        ) : activeTab === 'verdict' ? (
          <VerdictPanel
            key={submissionState?.submission?.id ?? 'none'}
            submission={submissionState?.submission}
            submitting={submissionState?.submitting}
            polling={submissionState?.polling}
            error={submissionState?.error}
            timedOut={submissionState?.timedOut}
            isMockResponse={submissionState?.isMockResponse}
            onRetryPoll={submissionState?.retryPoll}
          />
        ) : (
          <div className="rounded-lg border border-border-subtle bg-card/60 p-3.5 text-xs">
            {statusNotice ? (
              <div className="flex items-start gap-2.5">
                <Info
                  className={`mt-0.5 h-4 w-4 shrink-0 ${
                    statusNotice.tone === 'warning'
                      ? 'text-warning'
                      : 'text-accent'
                  }`}
                  aria-hidden="true"
                />
                <div className="space-y-1">
                  <p className="font-semibold text-text-primary">
                    {statusNotice.title}
                  </p>
                  <p className="leading-relaxed text-text-secondary">
                    {statusNotice.message}
                  </p>
                </div>
              </div>
            ) : (
              <p className="text-text-secondary">
                Ready. Write your Java or C solution above and click{' '}
                <span className="font-medium text-text-primary">Submit</span>{' '}
                to compile and judge on the Spring Boot backend.
              </p>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
