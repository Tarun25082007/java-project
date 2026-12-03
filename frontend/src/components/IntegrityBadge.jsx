import { Activity, ClipboardPaste, Clock, EyeOff, Keyboard, ShieldAlert } from 'lucide-react';
import {
  formatCodingDuration,
  formatIntegritySignal,
  getIntegrityLevelMeta,
} from '../utils/similarity';

export function IntegrityBadge({ level, score = null, compact = false }) {
  const meta = getIntegrityLevelMeta(level, score);
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-full border px-2 py-0.5 text-[11px] font-medium tabular-nums ${meta.classes}`}
    >
      <ShieldAlert className="h-3 w-3 shrink-0" aria-hidden="true" />
      <span>
        {compact ? meta.key : meta.label}
        {score != null ? ` (${score})` : ''}
      </span>
    </span>
  );
}

export function TelemetrySummaryPanel({ studentName, telemetry }) {
  if (!telemetry) {
    return (
      <div className="rounded-xl border border-border-subtle bg-surface/60 px-3.5 py-2.5 text-xs text-text-muted">
        <div className="flex items-center justify-between gap-2">
          <span className="font-medium text-text-secondary">{studentName}</span>
          <IntegrityBadge level="UNKNOWN" />
        </div>
        <p className="mt-1 text-[11px]">Submitted before editor telemetry was enabled.</p>
      </div>
    );
  }

  const signals = Array.isArray(telemetry.integritySignals) ? telemetry.integritySignals : [];

  return (
    <div className="rounded-xl border border-border-subtle bg-surface/80 p-3.5 text-xs">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-1.5 font-semibold text-text-primary">
          <Activity className="h-3.5 w-3.5 text-accent" aria-hidden="true" />
          <span>{studentName} — Editor Telemetry</span>
        </div>
        <IntegrityBadge level={telemetry.integrityLevel} score={telemetry.integrityScore} />
      </div>

      <div className="mt-2.5 grid grid-cols-2 gap-2 sm:grid-cols-4">
        <div className="rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5">
          <div className="flex items-center gap-1 text-[10px] text-text-muted">
            <ClipboardPaste className="h-3 w-3" aria-hidden="true" />
            <span>Pastes</span>
          </div>
          <p className="mt-0.5 font-mono text-xs font-semibold text-text-primary tabular-nums">
            {telemetry.pasteCount ?? 0} ({telemetry.pastedChars ?? 0} ch)
          </p>
        </div>

        <div className="rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5">
          <div className="flex items-center gap-1 text-[10px] text-text-muted">
            <Keyboard className="h-3 w-3" aria-hidden="true" />
            <span>Keystrokes</span>
          </div>
          <p className="mt-0.5 font-mono text-xs font-semibold text-text-primary tabular-nums">
            {telemetry.keystrokeCount ?? 0}
          </p>
        </div>

        <div className="rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5">
          <div className="flex items-center gap-1 text-[10px] text-text-muted">
            <EyeOff className="h-3 w-3" aria-hidden="true" />
            <span>Tab Switches</span>
          </div>
          <p className="mt-0.5 font-mono text-xs font-semibold text-text-primary tabular-nums">
            {telemetry.tabBlurCount ?? 0}
          </p>
        </div>

        <div className="rounded-lg border border-border-subtle bg-canvas px-2.5 py-1.5">
          <div className="flex items-center gap-1 text-[10px] text-text-muted">
            <Clock className="h-3 w-3" aria-hidden="true" />
            <span>Session Time</span>
          </div>
          <p className="mt-0.5 font-mono text-xs font-semibold text-text-primary tabular-nums">
            {formatCodingDuration(telemetry.codingDurationMs)}
          </p>
        </div>
      </div>

      {signals.length > 0 ? (
        <div className="mt-2.5 flex flex-wrap items-center gap-1.5">
          {signals.map((sig) => (
            <span
              key={sig}
              className="rounded-md border border-warning/30 bg-warning-muted/40 px-2 py-0.5 text-[10px] font-medium text-warning"
            >
              {formatIntegritySignal(sig)}
            </span>
          ))}
        </div>
      ) : (
        <p className="mt-2 text-[11px] text-text-secondary">
          No anomalous paste, blur, or timing flags triggered.
        </p>
      )}
    </div>
  );
}
