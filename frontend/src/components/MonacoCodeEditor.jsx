import Editor from '@monaco-editor/react';
import { Loader2 } from 'lucide-react';
import { memo, useEffect, useMemo, useRef } from 'react';

function handleEditorBeforeMount(monaco) {
  monaco.editor.defineTheme('codejudge-dark', {
    base: 'vs-dark',
    inherit: true,
    rules: [],
    colors: {
      'editor.background': '#0B1120',
      'editor.foreground': '#F8FAFC',
      'editor.lineHighlightBackground': '#111827',
      'editor.selectionBackground': '#1D4ED844',
      'editorLineNumber.foreground': '#475569',
      'editorLineNumber.activeForeground': '#94A3B8',
      'editorGutter.background': '#0B1120',
      'editorCursor.foreground': '#3B82F6',
      'editorIndentGuide.background1': '#1E293B',
      'editorIndentGuide.activeBackground1': '#334155',
    },
  });
}

export default memo(function MonacoCodeEditor({
  language,
  value,
  syncKey = 0,
  onChange,
  readOnly = false,
  fontSize = 14,
  wordWrap = 'off',
  tabSize = 4,
  onRun,
  onSubmit,
  onTelemetryEvent,
}) {
  const editorRef = useRef(null);
  const onRunRef = useRef(onRun);
  const onSubmitRef = useRef(onSubmit);
  const onTelemetryRef = useRef(onTelemetryEvent);
  const disposablesRef = useRef([]);

  useEffect(() => {
    const editor = editorRef.current;
    if (editor && typeof value === 'string' && editor.getValue() !== value) {
      editor.setValue(value);
    }
  }, [value, syncKey]);

  useEffect(() => {
    onRunRef.current = onRun;
  }, [onRun]);

  useEffect(() => {
    onSubmitRef.current = onSubmit;
  }, [onSubmit]);

  useEffect(() => {
    onTelemetryRef.current = onTelemetryEvent;
  }, [onTelemetryEvent]);

  useEffect(() => {
    return () => {
      for (const d of disposablesRef.current) {
        d?.dispose?.();
      }
      disposablesRef.current = [];
    };
  }, []);

  const handleMount = (editor, monaco) => {
    editorRef.current = editor;
    for (const d of disposablesRef.current) {
      d?.dispose?.();
    }
    disposablesRef.current = [];

    editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.Enter, () => {
      onRunRef.current?.();
    });
    editor.addCommand(
      monaco.KeyMod.CtrlCmd | monaco.KeyMod.Shift | monaco.KeyCode.Enter,
      () => {
        onSubmitRef.current?.();
      }
    );

    const pasteDisposable = editor.onDidPaste((event) => {
      const model = editor.getModel();
      const pastedText = model && event?.range ? model.getValueInRange(event.range) : '';
      const chars = pastedText.length;
      if (chars > 0) {
        onTelemetryRef.current?.({ type: 'paste', chars });
      }
    });

    const ignoredKeys = new Set([
      monaco.KeyCode.Shift,
      monaco.KeyCode.Ctrl,
      monaco.KeyCode.Alt,
      monaco.KeyCode.Meta,
      monaco.KeyCode.CapsLock,
      monaco.KeyCode.Escape,
      monaco.KeyCode.UpArrow,
      monaco.KeyCode.DownArrow,
      monaco.KeyCode.LeftArrow,
      monaco.KeyCode.RightArrow,
    ]);

    const keyDisposable = editor.onKeyDown((event) => {
      if (ignoredKeys.has(event.keyCode)) {
        return;
      }
      const isPasteShortcut = (event.ctrlKey || event.metaKey) && event.keyCode === monaco.KeyCode.KeyV;
      if (isPasteShortcut || (event.ctrlKey && !event.altKey) || event.metaKey) {
        return;
      }
      onTelemetryRef.current?.({ type: 'keystroke', count: 1 });
    });

    disposablesRef.current = [pasteDisposable, keyDisposable];
  };

  const editorOptions = useMemo(
    () => ({
      readOnly,
      minimap: { enabled: false },
      fontSize,
      lineHeight: Math.round(fontSize * 1.55),
      fontFamily: '"JetBrains Mono", ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace',
      lineNumbers: 'on',
      tabSize,
      insertSpaces: true,
      detectIndentation: false,
      autoIndent: 'full',
      formatOnPaste: true,
      scrollBeyondLastLine: false,
      automaticLayout: true,
      wordWrap,
      padding: { top: 12, bottom: 12 },
      renderLineHighlight: 'all',
      bracketPairColorization: { enabled: true },
    }),
    [readOnly, fontSize, tabSize, wordWrap]
  );

  return (
    <div className="relative h-full w-full overflow-hidden bg-canvas">
      <Editor
        height="100%"
        language={language}
        theme="codejudge-dark"
        defaultValue={value}
        onChange={(nextValue) => onChange?.(nextValue ?? '')}
        beforeMount={handleEditorBeforeMount}
        onMount={handleMount}
        loading={
          <div className="flex h-full items-center justify-center gap-2 bg-canvas text-xs text-text-secondary">
            <Loader2 className="h-4 w-4 animate-spin text-accent" aria-hidden="true" />
            <span>Loading Monaco Editor...</span>
          </div>
        }
        options={editorOptions}
      />
    </div>
  );
});
