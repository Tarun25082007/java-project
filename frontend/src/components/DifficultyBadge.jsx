const DIFFICULTY_STYLES = {
  EASY: {
    label: 'EASY',
    classes: 'border-success/30 bg-success-muted text-success',
    dot: 'bg-success',
  },
  MEDIUM: {
    label: 'MEDIUM',
    classes: 'border-warning/30 bg-warning-muted text-warning',
    dot: 'bg-warning',
  },
  HARD: {
    label: 'HARD',
    classes: 'border-danger/30 bg-danger-muted text-danger',
    dot: 'bg-danger',
  },
};

export default function DifficultyBadge({ difficulty }) {
  const normalized = typeof difficulty === 'string' ? difficulty.toUpperCase() : 'UNKNOWN';
  const style = DIFFICULTY_STYLES[normalized] ?? {
    label: normalized,
    classes: 'border-border-strong bg-surface text-text-secondary',
    dot: 'bg-text-muted',
  };

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-md border px-2 py-0.5 text-xs font-semibold tracking-wide ${style.classes}`}
    >
      <span className={`h-1.5 w-1.5 rounded-full ${style.dot}`} aria-hidden="true" />
      {style.label}
    </span>
  );
}
