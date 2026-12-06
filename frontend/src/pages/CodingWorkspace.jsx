import { AlertTriangle, Clock, Code2, FileText, Lock, RefreshCw } from 'lucide-react';
import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { toast } from 'sonner';
import MonacoCodeEditor from '../components/MonacoCodeEditor';
import ProblemDescriptionPanel from '../components/ProblemDescriptionPanel';
import { EmptyState, ErrorState, LoadingSkeleton } from '../components/StatusState';
import TestCasePanel from '../components/TestCasePanel';
import WorkspaceToolbar from '../components/WorkspaceToolbar';
import { useAuth } from '../context/authContextStore';
import { getMockProblemDetail } from '../data/mockProblems';
import { useSubmissionPolling } from '../hooks/useSubmissionPolling';
import {
  getLabById,
  getProblemById,
  getSubmissionResult,
  getSubmissions,
  IS_DEMO_MODE,
  runCode,
} from '../services/api';
import { CODE_TEMPLATES, getLanguageConfig } from '../utils/codeTemplates';

const EDITOR_SETTINGS_KEY = 'codejudge_editor_settings';
const DEFAULT_EDITOR_SETTINGS = { fontSize: 14, wordWrap: 'off', tabSize: 4 };

function loadEditorSettings() {
  try {
    const raw = window.localStorage.getItem(EDITOR_SETTINGS_KEY);
    if (!raw) return DEFAULT_EDITOR_SETTINGS;
    const parsed = JSON.parse(raw);
    return {
      fontSize: [12, 13, 14, 15, 16, 18].includes(Number(parsed?.fontSize))
        ? Number(parsed.fontSize)
        : 14,
      wordWrap: parsed?.wordWrap === 'on' ? 'on' : 'off',
      tabSize: [2, 4].includes(Number(parsed?.tabSize)) ? Number(parsed.tabSize) : 4,
    };
  } catch {
    return DEFAULT_EDITOR_SETTINGS;
  }
}

function getDraftUserScope(user) {
  if (user?.id != null) return String(user.id);
  if (user?.username) return String(user.username);
  return 'guest';
}

function getDraftStorageKey(problemId, language, userScope = 'guest') {
  return `codejudge_draft_${userScope}_${problemId}_${language}`;
}

function getStarterForProblem(problem, language) {
  const fromApi = problem?.starterCode?.[language];
  if (typeof fromApi === 'string' && fromApi.trim()) {
    return fromApi;
  }
  return CODE_TEMPLATES[language] || '';
}

function loadDraftCode(problemId, language, problem = null, userScope = 'guest') {
  try {
    const saved = window.localStorage.getItem(getDraftStorageKey(problemId, language, userScope));
    if (saved !== null) return saved;
  } catch {
    // Ignore storage failures
  }
  return getStarterForProblem(problem, language);
}

export default function CodingWorkspace() {
  const { id = '1' } = useParams();
  const [searchParams] = useSearchParams();
  const labId = searchParams.get('labId');
  const { user } = useAuth();
  const userScope = getDraftUserScope(user);
  return (
    <CodingWorkspaceContent
      key={`${id}-${labId || 'solo'}-${userScope}`}
      id={id}
      labId={labId}
      userScope={userScope}
    />
  );
}

function formatLabRemaining(endTimeStr) {
  if (!endTimeStr) return null;
  const diffMs = new Date(endTimeStr).getTime() - Date.now();
  if (!Number.isFinite(diffMs)) return null;
  if (diffMs <= 0) return 'Ended';
  const totalSec = Math.floor(diffMs / 1000);
  const hrs = Math.floor(totalSec / 3600);
  const mins = Math.floor((totalSec % 3600) / 60);
  const secs = totalSec % 60;
  return `${String(hrs).padStart(2, '0')}:${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

function LabCountdown({ endTime }) {
  const [remaining, setRemaining] = useState(() => formatLabRemaining(endTime));

  useEffect(() => {
    if (!endTime) return undefined;
    const timer = window.setInterval(() => {
      setRemaining(formatLabRemaining(endTime));
    }, 1000);
    return () => window.clearInterval(timer);
  }, [endTime]);

  if (!remaining) return null;
  return (
    <span className="font-mono text-xs font-semibold text-accent tabular-nums">
      {remaining === 'Ended' ? 'Lab Ended' : `Time Left: ${remaining}`}
    </span>
  );
}

function CodingWorkspaceContent({ id, labId, userScope }) {
  const { isAuthenticated, isInstructor, user, loading: authLoading } = useAuth();
  const navigate = useNavigate();

  const [problem, setProblem] = useState(null);
  const [labContext, setLabContext] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [usingMockData, setUsingMockData] = useState(false);
  const [reloadTick, setReloadTick] = useState(0);

  const [language, setLanguage] = useState('JAVA');
  const [code, setCode] = useState(() => loadDraftCode(id, 'JAVA', null, userScope));
  const [editorSyncKey, setEditorSyncKey] = useState(0);
  const codeRef = useRef(code);
  const [editorSettings, setEditorSettingsState] = useState(loadEditorSettings);

  const setEditorSettings = useCallback((nextSettings) => {
    setEditorSettingsState((prev) => {
      const resolved = typeof nextSettings === 'function' ? nextSettings(prev) : nextSettings;
      try {
        window.localStorage.setItem(EDITOR_SETTINGS_KEY, JSON.stringify(resolved));
      } catch {
        // Ignore storage failures
      }
      return resolved;
    });
  }, []);

  const [mobilePane, setMobilePane] = useState('editor');
  const [bottomTab, setBottomTab] = useState('samples');
  const [bottomExpanded, setBottomExpanded] = useState(false);
  const [panelHeightPx, setPanelHeightPx] = useState(210);
  const [customInput, setCustomInput] = useState('');

  const [running, setRunning] = useState(false);
  const [runResult, setRunResult] = useState(null);
  const [runError, setRunError] = useState(null);

  const [mySubmissions, setMySubmissions] = useState([]);
  const [submissionsLoadedKey, setSubmissionsLoadedKey] = useState(null);

  const [leftWidthPercent, setLeftWidthPercent] = useState(42);
  const splitContainerRef = useRef(null);
  const isDraggingSplitRef = useRef(false);
  const isDraggingBottomRef = useRef(false);
  const dragStartYRef = useRef(0);
  const dragStartHeightRef = useRef(210);
  const draftTimerRef = useRef(null);
  const languageRef = useRef(language);
  const problemRef = useRef(problem);

  useEffect(() => {
    languageRef.current = language;
  }, [language]);

  useEffect(() => {
    problemRef.current = problem;
  }, [problem]);
  const telemetryRef = useRef({
    startedAtMs: 0,
    keystrokeCount: 0,
    pasteCount: 0,
    pastedChars: 0,
    largestPasteChars: 0,
    tabBlurCount: 0,
    lastBlurAtMs: 0,
  });

  useEffect(() => {
    telemetryRef.current = {
      startedAtMs: Date.now(),
      keystrokeCount: 0,
      pasteCount: 0,
      pastedChars: 0,
      largestPasteChars: 0,
      tabBlurCount: 0,
      lastBlurAtMs: 0,
    };

    const recordBlur = () => {
      const now = Date.now();
      if (now - telemetryRef.current.lastBlurAtMs >= 500) {
        telemetryRef.current.tabBlurCount += 1;
        telemetryRef.current.lastBlurAtMs = now;
      }
    };

    const handleVisibilityChange = () => {
      if (document.hidden) {
        recordBlur();
      }
    };

    document.addEventListener('visibilitychange', handleVisibilityChange);
    window.addEventListener('blur', recordBlur);
    return () => {
      document.removeEventListener('visibilitychange', handleVisibilityChange);
      window.removeEventListener('blur', recordBlur);
    };
  }, [id]);

  const handleTelemetryEvent = useCallback((evt) => {
    if (!evt) return;
    if (evt.type === 'keystroke') {
      telemetryRef.current.keystrokeCount += evt.count || 1;
    } else if (evt.type === 'paste') {
      const chars = Number(evt.chars) || 0;
      if (chars > 0) {
        telemetryRef.current.pasteCount += 1;
        telemetryRef.current.pastedChars += chars;
        if (chars > telemetryRef.current.largestPasteChars) {
          telemetryRef.current.largestPasteChars = chars;
        }
      }
    }
  }, []);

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

  const currentSubmissionsKey = `${id}:${submission?.verdict ?? ''}`;
  const loadingMySubmissions = isAuthenticated && submissionsLoadedKey !== currentSubmissionsKey;

  useEffect(() => {
    if (!isAuthenticated) return;
    const controller = new AbortController();
    getSubmissions({ problemId: id, mine: true, size: 15, signal: controller.signal })
      .then((page) => {
        if (!controller.signal.aborted) {
          setMySubmissions(page.content || []);
        }
      })
      .catch(() => {
        // Ignore history fetch errors
      })
      .finally(() => {
        if (!controller.signal.aborted) setSubmissionsLoadedKey(currentSubmissionsKey);
      });
    return () => controller.abort();
  }, [id, isAuthenticated, currentSubmissionsKey]);

  useEffect(() => {
    if (authLoading) return;
    const controller = new AbortController();

    getProblemById(id, { signal: controller.signal })
      .then((data) => {
        if (controller.signal.aborted) return;
        setProblem(data);
        setError(null);
        setUsingMockData(false);
        setCode((prev) => {
          const currentLang = languageRef.current;
          let resolved = prev;
          try {
            const saved = window.localStorage.getItem(getDraftStorageKey(id, currentLang, userScope));
            if (saved !== null) resolved = saved;
            else if (data?.starterCode?.[currentLang]) resolved = data.starterCode[currentLang];
          } catch {
            if (data?.starterCode?.[currentLang]) resolved = data.starterCode[currentLang];
          }
          codeRef.current = resolved;
          return resolved;
        });
        setEditorSyncKey((k) => k + 1);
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
  }, [id, reloadTick, authLoading]);

  useEffect(() => {
    if (authLoading || !labId) return;
    const controller = new AbortController();
    getLabById(labId, { signal: controller.signal })
      .then((lab) => {
        if (controller.signal.aborted) return;
        setLabContext(lab);
        if (Array.isArray(lab?.allowedLanguages) && lab.allowedLanguages.length > 0) {
          const currentLang = languageRef.current;
          if (!lab.allowedLanguages.includes(currentLang)) {
            const nextLang = lab.allowedLanguages[0];
            languageRef.current = nextLang;
            const nextDraft = loadDraftCode(id, nextLang, problemRef.current);
            setLanguage(nextLang);
            codeRef.current = nextDraft;
            setCode(nextDraft);
            setEditorSyncKey((k) => k + 1);
          }
        }
      })
      .catch(() => {
        // Ignore if unauthenticated or unavailable
      });
    return () => controller.abort();
  }, [id, labId, authLoading]);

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
        draftTimerRef.current = null;
        try {
          window.localStorage.setItem(getDraftStorageKey(id, languageRef.current, userScope), codeRef.current);
        } catch {
          // Ignore storage failures
        }
      }
    };
  }, [id, userScope]);

  const handleRetry = () => {
    setLoading(true);
    setError(null);
    setUsingMockData(false);
    setReloadTick((prev) => prev + 1);
  };

  const handleCodeChange = useCallback((nextValue) => {
    codeRef.current = nextValue;
    if (draftTimerRef.current !== null) {
      window.clearTimeout(draftTimerRef.current);
    }
    draftTimerRef.current = window.setTimeout(() => {
      try {
        window.localStorage.setItem(getDraftStorageKey(id, languageRef.current, userScope), nextValue);
      } catch {
        // Ignore storage failures
      }
    }, 250);
  }, [id, userScope]);

  const isExamRunnerDisabled = Boolean(
    labContext?.hideVerdictsUntilEnd && labContext?.status === 'ACTIVE' && !isInstructor
  );

  const handleLanguageChange = useCallback(
    (nextLang) => {
      if (draftTimerRef.current !== null) {
        window.clearTimeout(draftTimerRef.current);
        draftTimerRef.current = null;
      }
      const prevLang = languageRef.current;
      try {
        window.localStorage.setItem(getDraftStorageKey(id, prevLang, userScope), codeRef.current);
      } catch {
        // Ignore
      }
      const nextDraft = loadDraftCode(id, nextLang, problemRef.current, userScope);
      languageRef.current = nextLang;
      setLanguage(nextLang);
      codeRef.current = nextDraft;
      setCode(nextDraft);
      setRunResult(null);
      setRunError(null);
      setEditorSyncKey((k) => k + 1);
    },
    [id, userScope]
  );

  const handleResetCode = useCallback(() => {
    if (draftTimerRef.current !== null) {
      window.clearTimeout(draftTimerRef.current);
      draftTimerRef.current = null;
    }
    const currentLang = languageRef.current;
    const starter = getStarterForProblem(problemRef.current, currentLang);
    codeRef.current = starter;
    setCode(starter);
    setRunResult(null);
    setRunError(null);
    setEditorSyncKey((k) => k + 1);
    telemetryRef.current = {
      startedAtMs: Date.now(),
      keystrokeCount: 0,
      pasteCount: 0,
      pastedChars: 0,
      largestPasteChars: 0,
      tabBlurCount: 0,
      lastBlurAtMs: 0,
    };
    try {
      window.localStorage.setItem(getDraftStorageKey(id, currentLang, userScope), starter);
    } catch {
      // Ignore
    }
    toast.info('Reset editor to starter template');
  }, [id, userScope]);

  const executeRun = useCallback(
    async (stdinOverride = null) => {
      if (isExamRunnerDisabled) {
        toast.info('Code runner is disabled during exam mode');
        return;
      }
      if (!isAuthenticated) {
        toast.error('Please sign in to run code');
        navigate('/login');
        return;
      }
      const currentCode = codeRef.current;
      if (!currentCode.trim()) {
        toast.error('Source code cannot be empty');
        return;
      }

      setBottomTab('run');
      setRunning(true);
      setRunResult(null);
      setRunError(null);

      try {
        const payload = {
          problemId: problemRef.current.id,
          language: languageRef.current,
          sourceCode: currentCode,
          ...(stdinOverride !== null ? { customInput: stdinOverride } : {}),
        };
        const result = await runCode(payload);
        setRunResult(result);
      } catch (err) {
        setRunError(err?.message || 'Failed to execute run.');
      } finally {
        setRunning(false);
      }
    },
    [isAuthenticated, isExamRunnerDisabled, navigate]
  );

  const handleRunClick = useCallback(() => executeRun(null), [executeRun]);

  const handleSubmitClick = useCallback(() => {
    if (!isAuthenticated) {
      toast.error('Please sign in to submit a solution');
      navigate('/login');
      return;
    }
    const currentCode = codeRef.current;
    if (!currentCode.trim()) {
      toast.error('Source code cannot be empty');
      return;
    }

    setBottomTab('verdict');
    const t = telemetryRef.current;
    const codingDurationMs = t.startedAtMs > 0 ? Math.max(0, Date.now() - t.startedAtMs) : 0;
    submitSolution({
      problemId: problemRef.current.id,
      studentName: user?.displayName,
      language: languageRef.current,
      sourceCode: currentCode,
      ...(labId ? { labId: Number(labId) } : {}),
      telemetry: {
        codingDurationMs,
        keystrokeCount: t.keystrokeCount,
        pasteCount: t.pasteCount,
        pastedChars: t.pastedChars,
        largestPasteChars: t.largestPasteChars,
        tabBlurCount: t.tabBlurCount,
      },
    });
  }, [isAuthenticated, labId, navigate, submitSolution, user?.displayName]);

  const handleToggleExpand = useCallback(() => {
    setBottomExpanded((prev) => !prev);
  }, []);

  const handleBottomResizeStart = useCallback(
    (e) => {
      isDraggingBottomRef.current = true;
      dragStartYRef.current = e.clientY;
      dragStartHeightRef.current = panelHeightPx;
    },
    [panelHeightPx]
  );

  const submissionState = useMemo(
    () => ({
      submitting,
      polling,
      submission,
      error: submissionError,
      timedOut,
      isMockResponse,
      retryPoll,
    }),
    [submitting, polling, submission, submissionError, timedOut, isMockResponse, retryPoll]
  );

  const handleLoadSubmissionCode = useCallback(async (subSummary) => {
    try {
      const detail = await getSubmissionResult(subSummary.id);
      if (detail?.sourceCode) {
        setLanguage(detail.language);
        codeRef.current = detail.sourceCode;
        setCode(detail.sourceCode);
        setEditorSyncKey((k) => k + 1);
        toast.success(`Loaded submission #${subSummary.id} (${detail.language})`);
      }
    } catch (err) {
      toast.error(err?.message || 'Unable to load submission code');
    }
  }, []);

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

      {labContext ? (
        <div className="flex flex-wrap items-center justify-between gap-2 border-b border-accent/25 bg-accent-muted/35 px-4 py-1.5 text-xs">
          <div className="flex flex-wrap items-center gap-2 text-text-primary">
            <Clock className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
            <span className="font-semibold">{labContext.title}</span>
            {labContext.courseCode ? (
              <span className="rounded bg-card px-1.5 py-0.5 font-mono text-[10px] text-text-secondary">
                {labContext.courseCode}
              </span>
            ) : null}
            {labContext.hideVerdictsUntilEnd ? (
              <span className="inline-flex items-center gap-1 rounded-full border border-warning/30 bg-warning-muted/50 px-2 py-0.5 text-[10px] font-medium text-warning">
                <Lock className="h-2.5 w-2.5" aria-hidden="true" />
                Exam Mode: Verdicts masked until lab ends
              </span>
            ) : null}
          </div>
          <LabCountdown endTime={labContext.endTime} />
        </div>
      ) : null}

      <WorkspaceToolbar
        problemId={problem.id}
        backTo={labId ? `/labs/${labId}` : '/problems'}
        backLabel={labId ? 'Back to Lab' : 'Problems'}
        allowedLanguages={labContext?.allowedLanguages || null}
        language={language}
        onLanguageChange={handleLanguageChange}
        onResetCode={handleResetCode}
        onRunClick={handleRunClick}
        onSubmitClick={handleSubmitClick}
        isRunning={running}
        isSubmitting={submitting || polling}
        runDisabled={isExamRunnerDisabled}
        runDisabledReason="Code runner is disabled during Exam Mode"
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
          className={`min-h-0 shrink-0 overflow-hidden border-r border-border-subtle bg-canvas max-lg:w-full! ${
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
              syncKey={editorSyncKey}
              onChange={handleCodeChange}
              fontSize={editorSettings.fontSize}
              wordWrap={editorSettings.wordWrap}
              tabSize={editorSettings.tabSize}
              onRun={handleRunClick}
              onSubmit={handleSubmitClick}
              onTelemetryEvent={handleTelemetryEvent}
            />
          </div>

          <TestCasePanel
            sampleTestCases={problem.sampleTestCases || []}
            activeTab={bottomTab}
            onTabChange={setBottomTab}
            expanded={bottomExpanded}
            onToggleExpand={handleToggleExpand}
            panelHeightPx={panelHeightPx}
            onResizeStart={handleBottomResizeStart}
            customInput={customInput}
            onCustomInputChange={setCustomInput}
            onRunCustomInput={executeRun}
            isRunning={running}
            runDisabled={isExamRunnerDisabled}
            runResult={runResult}
            runError={runError}
            submissionState={submissionState}
          />
        </section>
      </div>
    </div>
  );
}
