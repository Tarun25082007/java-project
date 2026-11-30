import Editor from '@monaco-editor/react';
import { Loader2 } from 'lucide-react';
import { useEffect, useRef } from 'react';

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

export default function MonacoCodeEditor({
  language,
  value,
  onChange,
  readOnly = false,
  fontSize = 14,
  wordWrap = 'off',
  tabSize = 4,
  onRun,
  onSubmit,
}) {
  const onRunRef = useRef(onRun);
  const onSubmitRef = useRef(onSubmit);

  useEffect(() => {
    onRunRef.current = onRun;
  }, [onRun]);

  useEffect(() => {
    onSubmitRef.current = onSubmit;
  }, [onSubmit]);

  const handleMount = (editor, monaco) => {
    editor.addCommand(monaco.KeyMod.CtrlCmd | monaco.KeyCode.Enter, () => {
      onRunRef.current?.();
    });
    editor.addCommand(
      monaco.KeyMod.CtrlCmd | monaco.KeyMod.Shift | monaco.KeyCode.Enter,
      () => {
        onSubmitRef.current?.();
      }
    );
  };

  return (
    <div className="relative h-full w-full overflow-hidden bg-canvas">
      <Editor
        height="100%"
        language={language}
        theme="codejudge-dark"
        value={value}
        onChange={(nextValue) => onChange?.(nextValue ?? '')}
        beforeMount={handleEditorBeforeMount}
        onMount={handleMount}
        loading={
          <div className="flex h-full items-center justify-center gap-2 bg-canvas text-xs text-text-secondary">
            <Loader2 className="h-4 w-4 animate-spin text-accent" aria-hidden="true" />
            <span>Loading Monaco Editor...</span>
          </div>
        }
        options={{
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
        }}
      />
    </div>
  );
}
