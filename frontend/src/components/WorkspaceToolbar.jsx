import { ArrowLeft, Play, RotateCcw, Send, User } from 'lucide-react';
import { Link } from 'react-router-dom';
import { SUPPORTED_LANGUAGES } from '../utils/codeTemplates';

export default function WorkspaceToolbar({
  problemId,
  language,
  onLanguageChange,
  studentName,
  onStudentNameChange,
  onResetCode,
  onRunClick,
  onSubmitClick,
  isSubmitting = false,
}) {
  return (
    <div className="flex flex-wrap items-center justify-between gap-2.5 border-b border-border-subtle bg-surface px-3 py-2.5 sm:px-4">
      <div className="flex items-center gap-2.5">
        <Link
          to="/problems"
          className="inline-flex items-center gap-1.5 rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-secondary transition-colors hover:bg-card-hover hover:text-text-primary"
        >
          <ArrowLeft className="h-3.5 w-3.5" aria-hidden="true" />
          <span>Problems</span>
        </Link>

        <span className="hidden font-mono text-xs text-text-muted sm:inline">
          Problem #{problemId}
        </span>
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <label className="relative flex items-center">
          <span className="sr-only">Student name</span>
          <User
            className="pointer-events-none absolute left-2.5 h-3.5 w-3.5 text-text-muted"
            aria-hidden="true"
          />
          <input
            type="text"
            value={studentName}
            onChange={(e) => onStudentNameChange(e.target.value)}
            placeholder="Student name"
            aria-label="Student name"
            className="w-28 rounded-lg border border-border-subtle bg-card py-1.5 pr-2.5 pl-8 text-xs text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none sm:w-36"
          />
        </label>

        <label className="flex items-center">
          <span className="sr-only">Programming language</span>
          <select
            value={language}
            onChange={(e) => onLanguageChange(e.target.value)}
            aria-label="Programming language"
            className="rounded-lg border border-border-subtle bg-card px-2.5 py-1.5 text-xs font-medium text-text-primary focus:border-accent focus:outline-none"
          >
            {SUPPORTED_LANGUAGES.map((lang) => (
              <option key={lang.id} value={lang.id}>
                {lang.label}
              </option>
            ))}
          </select>
        </label>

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
          title="Run sample check (pending dedicated backend Run endpoint)"
          className="inline-flex items-center gap-1.5 rounded-lg border border-border-strong bg-card px-3 py-1.5 text-xs font-medium text-text-primary transition-colors hover:bg-card-hover"
        >
          <Play className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
          <span>Run</span>
        </button>

        <button
          type="button"
          onClick={onSubmitClick}
          disabled={isSubmitting}
          className="inline-flex items-center gap-1.5 rounded-lg bg-accent px-3.5 py-1.5 text-xs font-semibold text-white transition-colors hover:bg-accent-hover disabled:opacity-60"
        >
          <Send className="h-3.5 w-3.5" aria-hidden="true" />
          <span>{isSubmitting ? 'Submitting...' : 'Submit'}</span>
        </button>
      </div>
    </div>
  );
}
