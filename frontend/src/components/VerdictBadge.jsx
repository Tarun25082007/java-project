import {
  AlertTriangle,
  CheckCircle2,
  Clock,
  Loader2,
  Terminal,
  XCircle,
} from 'lucide-react';

const VERDICT_CONFIG = {
  PENDING: {
    label: 'Pending',
    icon: Loader2,
    spin: true,
    classes: 'border-accent/30 bg-accent-muted text-accent',
  },
  SUBMITTED: {
    label: 'Submitted',
    icon: CheckCircle2,
    classes: 'border-accent/30 bg-accent-muted text-accent',
  },
  ACCEPTED: {
    label: 'Accepted',
    icon: CheckCircle2,
    classes: 'border-success/30 bg-success-muted text-success',
  },
  WRONG_ANSWER: {
    label: 'Wrong Answer',
    icon: XCircle,
    classes: 'border-danger/30 bg-danger-muted text-danger',
  },
  COMPILATION_ERROR: {
    label: 'Compilation Error',
    icon: Terminal,
    classes: 'border-warning/30 bg-warning-muted text-warning',
  },
  TIME_LIMIT_EXCEEDED: {
    label: 'Time Limit Exceeded',
    icon: Clock,
    classes: 'border-warning/30 bg-warning-muted text-warning',
  },
  RUNTIME_ERROR: {
    label: 'Runtime Error',
    icon: AlertTriangle,
    classes: 'border-danger/30 bg-danger-muted text-danger',
  },
  SYSTEM_ERROR: {
    label: 'System Error',
    icon: AlertTriangle,
    classes: 'border-danger/30 bg-danger-muted text-danger',
  },
};

export default function VerdictBadge({ verdict }) {
  const normalized = typeof verdict === 'string' ? verdict.toUpperCase() : 'PENDING';
  const config = VERDICT_CONFIG[normalized] ?? {
    label: normalized,
    icon: AlertTriangle,
    classes: 'border-border-strong bg-surface text-text-secondary',
  };

  const Icon = config.icon;

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-md border px-2.5 py-1 text-xs font-semibold ${config.classes}`}
    >
      <Icon
        className={`h-3.5 w-3.5 shrink-0 ${config.spin ? 'animate-spin' : ''}`}
        aria-hidden="true"
      />
      {config.label}
    </span>
  );
}
