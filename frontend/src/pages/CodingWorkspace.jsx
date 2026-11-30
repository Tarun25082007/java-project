import { AlertTriangle, Code2, FileText, RefreshCw } from 'lucide-react';
import { useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import MonacoCodeEditor from '../components/MonacoCodeEditor';
import ProblemDescriptionPanel from '../components/ProblemDescriptionPanel';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import TestCasePanel from '../components/TestCasePanel';
import WorkspaceToolbar from '../components/WorkspaceToolbar';
import { useRole } from '../context/roleUtils';
import { getMockProblemDetail } from '../data/mockProblems';
import { useSubmissionPolling } from '../hooks/useSubmissionPolling';
import { getProblemById } from '../services/api';
import { CODE_TEMPLATES, getLanguageConfig } from '../utils/codeTemplates';

function getDraftStorageKey(problemId, language) {
  return `codejudge_draft_${problemId}_${language}`;
}

function loadDraftCode(problemId, language) {
  try {
    const saved = window.localStorage.getItem(getDraftStorageKey(problemId, language));
    return saved !== null ? saved : CODE_TEMPLATES[language];
  } catch {
    return CODE_TEMPLATES[language];
  }
}

export default function CodingWorkspace() {
  const { id = '1' } = useParams();
  return <CodingWorkspaceContent key={id} id={id} />;
}

function CodingWorkspaceContent({ id }) {
  const { studentName, setStudentName } = useRole();

  const [problem, setProblem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [usingMockData, setUsingMockData] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  const [language, setLanguage] = useState('JAVA');
  const [code, setCode] = useState(() => loadDraftCode(id, 'JAVA'));

  const [mobilePane, setMobilePane] = useState('editor');
  const [bottomTab, setBottomTab] = useState('samples');
  const [bottomExpanded, setBottomExpanded] = useState(false);
  const [statusNotice, setStatusNotice] = useState(null);

  const [leftWidthPercent, setLeftWidthPercent] = useState(42);
  const splitContainerRef = useRef(null);
  const isDraggingRef = useRef(false);
  const draftTimerRef = useRef(null);

  const {
    submitting,
    polling,
    submission,
    error: submissionError,
    timedOut,
    isMockResponse,
    submitSolution,
    retryPoll,
  } = useSubmissionPolling();

  useEffect(() => {
    const controller = new AbortController();

    getProblemById(id, { signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        setProblem(data);
        setError(null);
        setUsingMockData(false);
        try {
          window.localStorage.setItem('codejudge_last_problem_id', String(data.id));
        } catch {
          // Ignore storage failures
        }
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;

        if (err?.isNetworkError) {
          const mock = getMockProblemDetail(id);
          if (mock) {
            setProblem(mock);
            setUsingMockData(true);
            setError(null);
          } else {
            setProblem(null);
            setUsingMockData(false);
            setError(`Problem #${id} was not found in offline mock data.`);
          }
        } else {
          setProblem(null);
          setUsingMockData(false);
          setError(err?.message || `Failed to load problem #${id}.`);
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      });

    return () => controller.abort();
  }, [id, reloadTick]);

  useEffect(() => {
    const handlePointerMove = (event) => {
      if (!isDraggingRef.current || !splitContainerRef.current) return;
      const rect = splitContainerRef.current.getBoundingClientRect();
      if (rect.width <= 0) return;
      const nextPercent = ((event.clientX - rect.left) / rect.width) * 100;
      const clamped = Math.min(65, Math.max(28, nextPercent));
      setLeftWidthPercent(Math.round(clamped * 10) / 10);
    };

    const handlePointerUp = () => {
      isDraggingRef.current = false;
    };

    window.addEventListener('pointermove', handlePointerMove);
    window.addEventListener('pointerup', handlePointerUp);
    return () => {
      window.removeEventListener('pointermove', handlePointerMove);
      window.removeEventListener('pointerup', handlePointerUp);
    };
  }, []);

  useEffect(() => {
    return () => {
      if (draftTimerRef.current !== null) {
        window.clearTimeout(draftTimerRef.current);
      }
    };
  }, []);

  const handleRetry = () => {
    setLoading(true);
    setError(null);
    setUsingMockData(false);
    setReloadTick((prev) => prev + 1);
  };

  const handleCodeChange = (nextValue) => {
    setCode(nextValue);
    if (draftTimerRef.current !== null) {
      window.clearTimeout(draftTimerRef.current);
    }
    draftTimerRef.current = window.setTimeout(() => {
      try {
        window.localStorage.setItem(getDraftStorageKey(id, language), nextValue);
      } catch {
        // Ignore storage failures
      }
    }, 300);
  };

  const handleLanguageChange = (nextLang) => {
    setLanguage(nextLang);
    setCode(loadDraftCode(id, nextLang));
  };

  const handleResetCode = () => {
    const template = CODE_TEMPLATES[language];
    setCode(template);
    try {
      window.localStorage.removeItem(getDraftStorageKey(id, language));
    } catch {
      // Ignore storage failures
    }
    setStatusNotice({
      tone: 'info',
      title: 'Code Reset',
      message: `Restored the default ${getLanguageConfig(language).filename} starter template.`,
    });
  };

  const handleRunClick = () => {
    setBottomTab('console');
    setStatusNotice({
      tone: 'warning',
      title: 'Run Endpoint Not Defined in API Contract',
      message:
        'CodeJudge never executes untrusted code in the browser. A dedicated custom-input / sample-only Run endpoint is pending backend integration. Use Submit to compile and judge against the backend test suite.',
    });
  };

  const handleSubmitClick = () => {
    if (!studentName.trim()) {
      setBottomTab('console');
      setStatusNotice({
        tone: 'warning',
        title: 'Student Name Required',
        message: 'Enter a student name in the toolbar before submitting.',
      });
      return;
    }
    if (!code.trim()) {
      setBottomTab('console');
      setStatusNotice({
        tone: 'warning',
        title: 'Source Code Required',
        message: 'Editor cannot be empty when submitting a solution.',
      });
      return;
    }

    setBottomTab('verdict');
    setBottomExpanded(true);
    submitSolution({
      problemId: problem?.id ?? id,
      studentName,
      language,
      sourceCode: code,
    });
  };

  const handleDividerKeyDown = (event) => {
    if (event.key === 'ArrowLeft') {
      event.preventDefault();
      setLeftWidthPercent((prev) => Math.max(28, prev - 2));
    } else if (event.key === 'ArrowRight') {
      event.preventDefault();
      setLeftWidthPercent((prev) => Math.min(65, prev + 2));
    }
  };

  if (loading) {
    return (
      <div className="mx-auto max-w-6xl space-y-4">
        <LoadingSkeleton rows={6} label="Loading coding workspace" />
      </div>
    );
  }

  if (error) {
    return (
      <div className="mx-auto max-w-3xl space-y-4 py-6">
        <ErrorState
          title="Unable to load problem"
          message={error}
          onRetry={handleRetry}
        />
        <div className="flex justify-center">
          <Link
            to="/problems"
            className="rounded-lg border border-border-subtle bg-card px-4 py-2 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
          >
            Back to Problems
          </Link>
        </div>
      </div>
    );
  }

  if (!problem) {
    return (
      <div className="mx-auto max-w-3xl py-6">
        <EmptyState
          title="Problem not found"
          description={`Problem #${id} could not be found.`}
          action={
            <Link
              to="/problems"
              className="rounded-lg bg-accent px-4 py-2 text-xs font-medium text-white transition-colors hover:bg-accent-hover"
            >
              Browse Problems
            </Link>
          }
        />
      </div>
    );
  }

  const languageConfig = getLanguageConfig(language);

  return (
    <div className="-m-4 flex h-[calc(100vh-3.5rem)] flex-col sm:-m-6">
      {usingMockData ? (
        <div
          role="status"
          className="flex flex-wrap items-center justify-between gap-2 border-b border-warning/30 bg-warning-muted/40 px-4 py-2 text-xs"
        >
          <div className="flex items-center gap-2">
            <AlertTriangle className="h-3.5 w-3.5 shrink-0 text-warning" aria-hidden="true" />
            <span className="text-text-primary">
              <strong className="text-warning">Offline Mock Data:</strong> Backend API unavailable. Viewing sample problem statement.
            </span>
          </div>
          <button
            type="button"
            onClick={handleRetry}
            className="inline-flex items-center gap-1 rounded border border-warning/40 bg-card px-2.5 py-1 font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className="h-3 w-3" aria-hidden="true" />
            Retry Live API
          </button>
        </div>
      ) : null}

      <WorkspaceToolbar
        problemId={problem.id}
        language={language}
        onLanguageChange={handleLanguageChange}
        studentName={studentName}
        onStudentNameChange={setStudentName}
        onResetCode={handleResetCode}
        onRunClick={handleRunClick}
        onSubmitClick={handleSubmitClick}
        isSubmitting={submitting || polling}
      />

      {/* Mobile / Tablet Pane Switcher */}
      <div className="flex border-b border-border-subtle bg-surface px-3 py-1.5 lg:hidden">
        <div className="grid w-full grid-cols-2 gap-1 rounded-lg bg-canvas p-1">
          <button
            type="button"
            onClick={() => setMobilePane('description')}
            aria-pressed={mobilePane === 'description'}
            className={`inline-flex items-center justify-center gap-1.5 rounded-md py-1.5 text-xs font-medium transition-colors ${
              mobilePane === 'description'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <FileText className="h-3.5 w-3.5" aria-hidden="true" />
            Description
          </button>
          <button
            type="button"
            onClick={() => setMobilePane('editor')}
            aria-pressed={mobilePane === 'editor'}
            className={`inline-flex items-center justify-center gap-1.5 rounded-md py-1.5 text-xs font-medium transition-colors ${
              mobilePane === 'editor'
                ? 'bg-card text-text-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
          >
            <Code2 className="h-3.5 w-3.5" aria-hidden="true" />
            Code Editor
          </button>
        </div>
      </div>

      {/* Split-Screen Workspace */}
      <div
        ref={splitContainerRef}
        className="flex min-h-0 flex-1 flex-col lg:flex-row"
      >
        <section
          aria-label="Problem description"
          style={{ '--left-pane-width': `${leftWidthPercent}%` }}
          className={`min-h-0 overflow-hidden border-border-subtle bg-card/40 lg:w-[var(--left-pane-width)] lg:shrink-0 lg:border-r ${
            mobilePane === 'description' ? 'flex flex-1 flex-col' : 'hidden lg:block'
          }`}
        >
          <ProblemDescriptionPanel problem={problem} />
        </section>

        {/* Desktop Draggable Splitter */}
        <div
          role="separator"
          tabIndex={0}
          aria-orientation="vertical"
          aria-label="Resize problem description and code editor panels"
          aria-valuemin={28}
          aria-valuemax={65}
          aria-valuenow={Math.round(leftWidthPercent)}
          onPointerDown={() => {
            isDraggingRef.current = true;
          }}
          onKeyDown={handleDividerKeyDown}
          className="hidden w-1.5 shrink-0 cursor-col-resize items-center justify-center bg-surface transition-colors hover:bg-accent/50 lg:flex"
        >
          <span className="h-8 w-0.5 rounded-full bg-border-strong" aria-hidden="true" />
        </div>

        <section
          aria-label="Code editor and test cases"
          className={`min-h-0 min-w-0 flex-1 flex-col ${
            mobilePane === 'editor' ? 'flex' : 'hidden lg:flex'
          }`}
        >
          <div className="flex items-center justify-between border-b border-border-subtle bg-surface/70 px-4 py-1.5 text-xs text-text-secondary">
            <span className="font-mono text-text-primary">
              {languageConfig.filename}
            </span>
            <span className="text-[11px] text-text-muted">
              Spaces: 4 · Dark IDE
            </span>
          </div>

          <div className="min-h-0 flex-1">
            <MonacoCodeEditor
              language={languageConfig.monacoLanguage}
              value={code}
              onChange={handleCodeChange}
            />
          </div>

          <TestCasePanel
            sampleTestCases={problem.sampleTestCases}
            activeTab={bottomTab}
            onTabChange={setBottomTab}
            statusNotice={statusNotice}
            expanded={bottomExpanded}
            onToggleExpand={() => setBottomExpanded((prev) => !prev)}
            submissionState={{
              submission,
              submitting,
              polling,
              error: submissionError,
              timedOut,
              isMockResponse,
              retryPoll,
            }}
          />
        </section>
      </div>
    </div>
  );
}
