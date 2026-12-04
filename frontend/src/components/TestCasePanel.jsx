import { ChevronDown, ChevronUp, Play, ShieldCheck, Terminal } from 'lucide-react';
import { memo, useState } from 'react';
import VerdictBadge from './VerdictBadge';
import VerdictPanel from './VerdictPanel';

export default memo(function TestCasePanel({
  sampleTestCases = [],
  activeTab,
  onTabChange,
  expanded,
  onToggleExpand,
  panelHeightPx = 210,
  onResizeStart,
  customInput = '',
  onCustomInputChange,
  onRunCustomInput,
  isRunning = false,
  runDisabled = false,
  runResult = null,
  runError = null,
  submissionState,
}) {
  const [selectedCaseIndex, setSelectedCaseIndex] = useState(0);

  const safeIndex = selectedCaseIndex < sampleTestCases.length ? selectedCaseIndex : 0;
  const activeSample = sampleTestCases[safeIndex] || null;

  return (
    <div className="flex flex-col border-t border-border-subtle bg-surface">
      {onResizeStart ? (
        <div
          role="separator"
          aria-orientation="horizontal"
          aria-label="Resize output panel"
          onPointerDown={onResizeStart}
          className="h-1.5 cursor-row-resize bg-border-subtle/50 transition-colors hover:bg-accent"
        />
      ) : null}

      <div className="flex items-center justify-between gap-2 border-b border-border-subtle px-3 py-2">
        <div className="flex flex-wrap items-center gap-1" role="tablist" aria-label="Workspace output tabs">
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
            aria-selected={activeTab === 'custom'}
            onClick={() => onTabChange('custom')}
            className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              activeTab === 'custom'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <Terminal className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
            <span>Custom Input</span>
          </button>

          <button
            type="button"
            role="tab"
            aria-selected={activeTab === 'run'}
            onClick={() => onTabChange('run')}
            className={`inline-flex items-center gap-1.5 rounded-md px-2.5 py-1 text-xs font-medium transition-colors ${
              activeTab === 'run'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <Play className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
            <span>Run Output</span>
            {runResult?.verdict ? <VerdictBadge verdict={runResult.verdict} /> : null}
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
        style={{ height: expanded ? '320px' : `${panelHeightPx}px` }}
        className="overflow-y-auto p-3"
        role="tabpanel"
      >
        {activeTab === 'samples' ? (
          sampleTestCases.length === 0 ? (
            <p className="text-xs text-text-secondary">
              No sample test cases available for this problem. Use the Custom Input tab to test.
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
        ) : activeTab === 'custom' ? (
          <div className="space-y-2.5">
            <div className="flex items-center justify-between gap-2">
              <label htmlFor="custom-stdin" className="text-xs font-medium text-text-secondary">
                Custom Standard Input (stdin)
              </label>
              <button
                type="button"
                disabled={isRunning || runDisabled}
                onClick={() => onRunCustomInput?.(customInput)}
                className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3 py-1 text-xs font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-60"
              >
                <Play className="h-3 w-3" aria-hidden="true" />
                <span>{isRunning ? 'Running...' : 'Run Custom Input'}</span>
              </button>
            </div>
            {runDisabled ? (
              <p className="rounded-lg border border-warning/30 bg-warning-muted/35 px-3 py-1.5 text-[11px] text-warning">
                Custom input runner is disabled while Exam Mode is active. Use Submit to evaluate.
              </p>
            ) : null}
            <textarea
              id="custom-stdin"
              rows={5}
              value={customInput}
              onChange={(e) => onCustomInputChange?.(e.target.value)}
              placeholder="Enter custom stdin for your program..."
              className="w-full rounded-lg border border-border-subtle bg-canvas p-2.5 font-mono text-xs text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none"
            />
          </div>
        ) : activeTab === 'run' ? (
          <VerdictPanel
            mode="run"
            submission={runResult}
            submitting={isRunning}
            error={runError}
          />
        ) : (
          <VerdictPanel
            mode="submit"
            key={submissionState?.submission?.id ?? 'none'}
            submission={submissionState?.submission}
            submitting={submissionState?.submitting}
            polling={submissionState?.polling}
            error={submissionState?.error}
            timedOut={submissionState?.timedOut}
            isMockResponse={submissionState?.isMockResponse}
            onRetryPoll={submissionState?.retryPoll}
          />
        )}
      </div>
    </div>
  );
});
