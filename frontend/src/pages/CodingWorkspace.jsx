import { AlertTriangle, Code2, FileText, RefreshCw } from 'lucide-react';
import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { toast } from 'sonner';
import MonacoCodeEditor from '../components/MonacoCodeEditor';
import ProblemDescriptionPanel from '../components/ProblemDescriptionPanel';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import TestCasePanel from '../components/TestCasePanel';
import WorkspaceToolbar from '../components/WorkspaceToolbar';
import { useAuth } from '../context/AuthContext';
import { getMockProblemDetail } from '../data/mockProblems';
import { useSubmissionPolling } from '../hooks/useSubmissionPolling';
import {
  getProblemById,
  getSubmissionResult,
  getSubmissions,
  IS_DEMO_MODE,
  runCode,
} from '../services/api';
import { CODE_TEMPLATES, getLanguageConfig } from '../utils/codeTemplates';

function getDraftStorageKey(problemId, language) {
  return `codejudge_draft_${problemId}_${language}`;
}

function getStarterForProblem(problem, language) {
  const fromApi = problem?.starterCode?.[language];
  if (typeof fromApi === 'string' && fromApi.trim()) {
    return fromApi;
  }
  return CODE_TEMPLATES[language] || '';
}

function loadDraftCode(problemId, language, problem = null) {
  try {
    const saved = window.localStorage.getItem(getDraftStorageKey(problemId, language));
    if (saved !== null) return saved;
  } catch {
    // Ignore storage failures
  }
  return getStarterForProblem(problem, language);
}

export default function CodingWorkspace() {
  const { id = '1' } = useParams();
  return <CodingWorkspaceContent key={id} id={id} />;
}

function CodingWorkspaceContent({ id }) {
  const { isAuthenticated, user } = useAuth();
  const navigate = useNavigate();

  const [problem, setProblem] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [usingMockData, setUsingMockData] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  const [language, setLanguage] = useState('JAVA');
  const [code, setCode] = useState(() => loadDraftCode(id, 'JAVA'));
  const [editorSettings, setEditorSettings] = useState({
    fontSize: 14,
    wordWrap: 'off',
    tabSize: 4,
  });

  const [mobilePane, setMobilePane] = useState('editor');
  const [bottomTab, setBottomTab] = useState('samples');
  const [bottomExpanded, setBottomExpanded] = useState(false);
  const [panelHeightPx, setPanelHeightPx] = useState(210);
  const [customInput, setCustomInput] = useState('');

  const [running, setRunning] = useState(false);
  const [runResult, setRunResult] = useState(null);
  const [runError, setRunError] = useState(null);

  const [mySubmissions, setMySubmissions] = useState([]);
  const [loadingMySubmissions, setLoadingMySubmissions] = useState(false);

  const [leftWidthPercent, setLeftWidthPercent] = useState(42);
  const splitContainerRef = useRef(null);
  const isDraggingSplitRef = useRef(false);
  const isDraggingBottomRef = useRef(false);
  const dragStartYRef = useRef(0);
  const dragStartHeightRef = useRef(210);
  const draftTimerRef = useRef(null);
  const languageRef = useRef(language);
  languageRef.current = language;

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

  const fetchMySubmissions = useCallback(async () => {
    if (!isAuthenticated) return;
    setLoadingMySubmissions(true);
    try {
      const page = await getSubmissions({ problemId: id, mine: true, size: 15 });
      setMySubmissions(page.content || []);
    } catch {
      // Ignore history fetch errors
    } finally {
      setLoadingMySubmissions(false);
    }
  }, [id, isAuthenticated]);

  useEffect(() => {
    const controller = new AbortController();

    getProblemById(id, { signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        setProblem(data);
        setError(null);
        setUsingMockData(false);
        setCode((prev) => {
          const currentLang = languageRef.current;
          try {
            const saved = window.localStorage.getItem(getDraftStorageKey(id, currentLang));
            if (saved !== null) return saved;
          } catch {
            // Ignore
          }
          return data?.starterCode?.[currentLang] || prev;
        });
        if (data?.sampleTestCases?.[0]?.input) {
          setCustomInput((prev) => prev || data.sampleTestCases[0].input);
        }
        try {
          window.localStorage.setItem('codejudge_last_problem_id', String(data.id));
        } catch {
          // Ignore
        }
      })
      .catch((err) => {
        if (err?.name === 'AbortError' || controller.signal.aborted) return;

        if (err?.isNetworkError && IS_DEMO_MODE) {
          const mock = getMockProblemDetail(id);
          if (mock) {
            setProblem(mock);
            setUsingMockData(true);
            setError(null);
          } else {
            setProblem(null);
            setError(`Problem #${id} was not found in offline demo data.`);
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
  }, [id, reloadTick]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    fetchMySubmissions();
  }, [fetchMySubmissions]);

  useEffect(() => {
    if (submission && submission.verdict && submission.verdict !== 'PENDING') {
      fetchMySubmissions();
    }
  }, [submission?.verdict, fetchMySubmissions]); // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    const handlePointerMove = (event) => {
      if (isDraggingSplitRef.current && splitContainerRef.current) {
        const rect = splitContainerRef.current.getBoundingClientRect();
        if (rect.width > 0) {
          const nextPercent = ((event.clientX - rect.left) / rect.width) * 100;
          const clamped = Math.min(65, Math.max(28, nextPercent));
          setLeftWidthPercent(Math.round(clamped * 10) / 10);
        }
      }
      if (isDraggingBottomRef.current) {
        const delta = dragStartYRef.current - event.clientY;
        const nextHeight = Math.min(460, Math.max(130, dragStartHeightRef.current + delta));
        setPanelHeightPx(Math.round(nextHeight));
      }
    };

    const handlePointerUp = () => {
      isDraggingSplitRef.current = false;
      isDraggingBottomRef.current = false;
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
    }, 250);
  };

  const handleLanguageChange = (nextLang) => {
    if (draftTimerRef.current !== null) {
      window.clearTimeout(draftTimerRef.current);
      draftTimerRef.current = null;
    }
    try {
      window.localStorage.setItem(getDraftStorageKey(id, language), code);
    } catch {
      // Ignore
    }
    setLanguage(nextLang);
    setCode(loadDraftCode(id, nextLang, problem));
  };

  const handleResetCode = () => {
    if (draftTimerRef.current !== null) {
      window.clearTimeout(draftTimerRef.current);
      draftTimerRef.current = null;
    }
    const starter = getStarterForProblem(problem, language);
    setCode(starter);
    try {
      window.localStorage.setItem(getDraftStorageKey(id, language), starter);
    } catch {
      // Ignore
    }
    toast.info('Reset editor to starter template');
  };

  const executeRun = async (stdinOverride = null) => {
    if (!isAuthenticated) {
      toast.error('Please sign in to run code');
      navigate('/login');
      return;
    }
    if (!code.trim()) {
      toast.error('Source code cannot be empty');
      return;
    }

    setBottomTab('run');
    setRunning(true);
    setRunResult(null);
    setRunError(null);

    try {
      const payload = {
        problemId: problem.id,
        language,
        sourceCode: code,
        ...(stdinOverride !== null ? { customInput: stdinOverride } : {}),
      };
      const result = await runCode(payload);
      setRunResult(result);
    } catch (err) {
      setRunError(err?.message || 'Failed to execute run.');
    } finally {
      setRunning(false);
    }
  };

  const handleRunClick = () => executeRun(null);

  const handleSubmitClick = () => {
    if (!isAuthenticated) {
      toast.error('Please sign in to submit a solution');
      navigate('/login');
      return;
    }
    if (!code.trim()) {
      toast.error('Source code cannot be empty');
      return;
    }

    setBottomTab('verdict');
    submitSolution({
      problemId: problem.id,
      studentName: user?.displayName,
      language,
      sourceCode: code,
    });
  };

  const handleLoadSubmissionCode = async (subSummary) => {
    try {
      const detail = await getSubmissionResult(subSummary.id);
      if (detail?.sourceCode) {
        setLanguage(detail.language);
        setCode(detail.sourceCode);
        toast.success(`Loaded submission #${subSummary.id} (${detail.language})`);
      }
    } catch (err) {
      toast.error(err?.message || 'Unable to load submission code');
    }
  };

  if (loading) {
    return (
      <div className="space-y-4">
        <LoadingSkeleton lines={2} />
        <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
          <LoadingSkeleton lines={8} />
          <LoadingSkeleton lines={8} />
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="mx-auto max-w-2xl py-8">
        <ErrorState
          title="Could not load coding workspace"
          message={error}
          onRetry={handleRetry}
        />
      </div>
    );
  }

  if (!problem) {
    return (
      <div className="mx-auto max-w-2xl py-8">
        <EmptyState
          title="Problem unavailable"
          description="Select a problem from the problem bank to begin coding."
          action={
            <Link
              to="/problems"
              className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-4 py-2 text-xs font-medium text-white hover:bg-accent-hover"
            >
              Browse Problems
            </Link>
          }
        />
      </div>
    );
  }

  const langConfig = getLanguageConfig(language);

  return (
    <div className="-m-4 flex h-[calc(100vh-3.5rem)] flex-col overflow-hidden sm:-m-6">
      {usingMockData ? (
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-warning/30 bg-warning-muted/40 px-4 py-2 text-xs">
          <div className="flex items-center gap-2 text-text-primary">
            <AlertTriangle className="h-3.5 w-3.5 text-warning" aria-hidden="true" />
            <span>Demo mode: displaying offline sample problem data.</span>
          </div>
          <button
            type="button"
            onClick={handleRetry}
            className="inline-flex items-center gap-1 rounded border border-warning/40 bg-card px-2 py-1 text-[11px] font-medium text-text-primary hover:bg-card-hover"
          >
            <RefreshCw className="h-3 w-3" aria-hidden="true" />
            Reconnect
          </button>
        </div>
      ) : null}

      <WorkspaceToolbar
        problemId={problem.id}
        language={language}
        onLanguageChange={handleLanguageChange}
        onResetCode={handleResetCode}
        onRunClick={handleRunClick}
        onSubmitClick={handleSubmitClick}
        isRunning={running}
        isSubmitting={submitting || polling}
        editorSettings={editorSettings}
        onEditorSettingsChange={setEditorSettings}
      />

      <div className="flex border-b border-border-subtle bg-surface px-3 py-1.5 lg:hidden">
        <div className="grid w-full grid-cols-2 gap-1 rounded-lg border border-border-subtle bg-canvas p-1">
          <button
            type="button"
            onClick={() => setMobilePane('problem')}
            className={`inline-flex items-center justify-center gap-1.5 rounded-md py-1.5 text-xs font-medium ${
              mobilePane === 'problem' ? 'bg-card text-text-primary' : 'text-text-secondary'
            }`}
          >
            <FileText className="h-3.5 w-3.5" aria-hidden="true" />
            Problem
          </button>
          <button
            type="button"
            onClick={() => setMobilePane('editor')}
            className={`inline-flex items-center justify-center gap-1.5 rounded-md py-1.5 text-xs font-medium ${
              mobilePane === 'editor' ? 'bg-card text-text-primary' : 'text-text-secondary'
            }`}
          >
            <Code2 className="h-3.5 w-3.5" aria-hidden="true" />
            Editor
          </button>
        </div>
      </div>

      <div ref={splitContainerRef} className="flex min-h-0 flex-1 overflow-hidden">
        <section
          aria-label="Problem statement"
          style={{ width: `${leftWidthPercent}%` }}
          className={`min-h-0 shrink-0 overflow-hidden border-r border-border-subtle bg-canvas max-lg:!w-full ${
            mobilePane === 'problem' ? 'block w-full' : 'hidden lg:block'
          }`}
        >
          <ProblemDescriptionPanel
            problem={problem}
            mySubmissions={mySubmissions}
            loadingSubmissions={loadingMySubmissions}
            onLoadSubmissionCode={handleLoadSubmissionCode}
          />
        </section>

        <div
          role="separator"
          aria-orientation="vertical"
          aria-label="Resize problem and editor panels"
          onPointerDown={() => {
            isDraggingSplitRef.current = true;
          }}
          className="hidden w-1.5 shrink-0 cursor-col-resize bg-border-subtle/50 transition-colors hover:bg-accent lg:block"
        />

        <section
          aria-label="Code editor and results"
          className={`flex min-h-0 min-w-0 flex-1 flex-col overflow-hidden bg-canvas ${
            mobilePane === 'editor' ? 'flex' : 'hidden lg:flex'
          }`}
        >
          <div className="flex items-center justify-between border-b border-border-subtle bg-surface/70 px-3 py-1.5 text-xs">
            <span className="font-mono text-text-secondary">{langConfig.filename}</span>
            <span className="text-[11px] text-text-muted">Auto-saved locally</span>
          </div>

          <div className="min-h-0 flex-1">
            <MonacoCodeEditor
              language={langConfig.monacoLanguage}
              value={code}
              onChange={handleCodeChange}
              fontSize={editorSettings.fontSize}
              wordWrap={editorSettings.wordWrap}
              tabSize={editorSettings.tabSize}
              onRun={handleRunClick}
              onSubmit={handleSubmitClick}
            />
          </div>

          <TestCasePanel
            sampleTestCases={problem.sampleTestCases || []}
            activeTab={bottomTab}
            onTabChange={setBottomTab}
            expanded={bottomExpanded}
            onToggleExpand={() => setBottomExpanded((prev) => !prev)}
            panelHeightPx={panelHeightPx}
            onResizeStart={(e) => {
              isDraggingBottomRef.current = true;
              dragStartYRef.current = e.clientY;
              dragStartHeightRef.current = panelHeightPx;
            }}
            customInput={customInput}
            onCustomInputChange={setCustomInput}
            onRunCustomInput={(stdin) => executeRun(stdin)}
            isRunning={running}
            runResult={runResult}
            runError={runError}
            submissionState={{
              submitting,
              polling,
              submission,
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
