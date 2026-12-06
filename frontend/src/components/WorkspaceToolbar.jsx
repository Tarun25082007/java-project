import { ArrowLeft, Play, RotateCcw, Send, Settings2 } from 'lucide-react';
import { memo, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { SUPPORTED_LANGUAGES } from '../utils/codeTemplates';
import DarkSelect from './DarkSelect';

export default memo(function WorkspaceToolbar({
  problemId,
  backTo = '/problems',
  backLabel = 'Problems',
  allowedLanguages = null,
  language,
  onLanguageChange,
  onResetCode,
  onRunClick,
  onSubmitClick,
  isRunning = false,
  isSubmitting = false,
  runDisabled = false,
  runDisabledReason = '',
  editorSettings = { fontSize: 14, wordWrap: 'off', tabSize: 4 },
  onEditorSettingsChange,
}) {
  const [settingsOpen, setSettingsOpen] = useState(false);
  const settingsContainerRef = useRef(null);

  useEffect(() => {
    if (!settingsOpen) return undefined;
    const handlePointerDown = (e) => {
      if (settingsContainerRef.current && !settingsContainerRef.current.contains(e.target)) {
        setSettingsOpen(false);
      }
    };
    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        setSettingsOpen(false);
      }
    };
    document.addEventListener('pointerdown', handlePointerDown);
    document.addEventListener('keydown', handleKeyDown);
    return () => {
      document.removeEventListener('pointerdown', handlePointerDown);
      document.removeEventListener('keydown', handleKeyDown);
    };
  }, [settingsOpen]);
  const availableLanguages =
    Array.isArray(allowedLanguages) && allowedLanguages.length > 0
      ? SUPPORTED_LANGUAGES.filter((l) => allowedLanguages.includes(l.id))
      : SUPPORTED_LANGUAGES;

  return (
    <div className="relative z-20 flex flex-wrap items-center justify-between gap-2.5 border-b border-border-subtle bg-surface px-3 py-2.5 sm:px-4">
      <div className="flex items-center gap-2.5">
        <Link
          to={backTo}
          className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
        >
          <ArrowLeft className="h-3.5 w-3.5" aria-hidden="true" />
          <span>{backLabel}</span>
        </Link>

        <span className="hidden font-mono text-xs text-text-muted sm:inline">
          Problem #{problemId}
        </span>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <DarkSelect
          value={language}
          onChange={onLanguageChange}
          ariaLabel="Programming language"
          buttonClassName="bg-card"
          options={availableLanguages.map((lang) => ({
            value: lang.id,
            label: lang.label,
          }))}
        />

        <div className="relative" ref={settingsContainerRef}>
          <button
            type="button"
            onClick={() => setSettingsOpen((prev) => !prev)}
            title="Editor settings"
            aria-label="Editor settings"
            className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
          >
            <Settings2 className="h-3.5 w-3.5" aria-hidden="true" />
            <span className="hidden md:inline">Editor</span>
          </button>

          {settingsOpen ? (
            <div className="absolute left-0 z-40 mt-2 w-60 rounded-xl border border-border-subtle bg-surface p-3.5 shadow-2xl sm:right-0 sm:left-auto">
              <p className="mb-3 text-xs font-semibold text-text-primary">Editor Preferences</p>
              <div className="space-y-3 text-xs">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-text-secondary">Font Size</span>
                  <DarkSelect
                    value={editorSettings.fontSize}
                    onChange={(val) =>
                      onEditorSettingsChange?.({
                        ...editorSettings,
                        fontSize: Number(val),
                      })
                    }
                    ariaLabel="Font Size"
                    menuAlign="right"
                    buttonClassName="h-7 px-2"
                    options={[12, 13, 14, 15, 16, 18].map((sz) => ({
                      value: sz,
                      label: `${sz}px`,
                    }))}
                  />
                </div>

                <div className="flex items-center justify-between gap-2">
                  <span className="text-text-secondary">Tab Size</span>
                  <DarkSelect
                    value={editorSettings.tabSize}
                    onChange={(val) =>
                      onEditorSettingsChange?.({
                        ...editorSettings,
                        tabSize: Number(val),
                      })
                    }
                    ariaLabel="Tab Size"
                    menuAlign="right"
                    buttonClassName="h-7 px-2"
                    options={[2, 4].map((tab) => ({
                      value: tab,
                      label: `${tab} spaces`,
                    }))}
                  />
                </div>

                <div className="flex items-center justify-between gap-2">
                  <span className="text-text-secondary">Word Wrap</span>
                  <DarkSelect
                    value={editorSettings.wordWrap}
                    onChange={(val) =>
                      onEditorSettingsChange?.({
                        ...editorSettings,
                        wordWrap: val,
                      })
                    }
                    ariaLabel="Word Wrap"
                    menuAlign="right"
                    buttonClassName="h-7 px-2"
                    options={[
                      { value: 'off', label: 'Off' },
                      { value: 'on', label: 'On' },
                    ]}
                  />
                </div>
              </div>
            </div>
          ) : null}
        </div>

        <button
          type="button"
          onClick={onResetCode}
          title="Reset code to starter template"
          className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
        >
          <RotateCcw className="h-3.5 w-3.5" aria-hidden="true" />
          <span className="hidden sm:inline">Reset</span>
        </button>

        <button
          type="button"
          onClick={onRunClick}
          disabled={isRunning || isSubmitting || runDisabled}
          title={
            runDisabled
              ? runDisabledReason || 'Code runner is disabled during Exam Mode'
              : 'Run code (Ctrl/Cmd + Enter)'
          }
          className="inline-flex items-center gap-1.5 rounded-lg border border-border-strong bg-card px-3 py-1.5 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover disabled:opacity-60"
        >
          <Play className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
          <span>{isRunning ? 'Running...' : 'Run'}</span>
          <kbd className="hidden rounded bg-canvas px-1 py-0.5 font-mono text-[10px] text-text-muted xl:inline">
            Ctrl+↵
          </kbd>
        </button>

        <button
          type="button"
          onClick={onSubmitClick}
          disabled={isRunning || isSubmitting}
          title="Submit solution (Ctrl/Cmd + Shift + Enter)"
          className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3.5 py-1.5 text-xs font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-60"
        >
          <Send className="h-3.5 w-3.5" aria-hidden="true" />
          <span>{isSubmitting ? 'Submitting...' : 'Submit'}</span>
        </button>
      </div>
    </div>
  );
});
