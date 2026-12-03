export function getSimilarityLevel(similarityPercent) {
  const value = Number(similarityPercent) || 0;
  if (value >= 75) {
    return {
      key: 'HIGH',
      label: 'High',
      classes: 'border-danger/30 bg-danger-muted text-danger',
      barClass: 'bg-danger',
      cellClass: 'border-danger/40 bg-danger/20 text-danger',
    };
  }
  if (value >= 50) {
    return {
      key: 'MODERATE',
      label: 'Moderate',
      classes: 'border-warning/30 bg-warning-muted text-warning',
      barClass: 'bg-warning',
      cellClass: 'border-warning/40 bg-warning/20 text-warning',
    };
  }
  return {
    key: 'LOW',
    label: 'Low',
    classes: 'border-success/30 bg-success-muted text-success',
    barClass: 'bg-success',
    cellClass: 'border-success/30 bg-success/15 text-success',
  };
}

const SIGNAL_LABELS = {
  BULK_PASTE: 'Bulk Paste',
  LARGE_PASTE: 'Large Paste',
  HIGH_PASTE_RATIO: 'High Paste Ratio',
  MODERATE_PASTE_RATIO: 'Moderate Paste Ratio',
  MINIMAL_TYPING: 'Minimal Typing',
  LOW_KEYSTROKE_RATIO: 'Low Keystroke Ratio',
  RAPID_SUBMISSION: 'Rapid Submit',
  FREQUENT_TAB_SWITCHES: '5+ Tab Switches',
  TAB_SWITCHES: 'Tab Switches',
};

export function formatIntegritySignal(signal) {
  const key = String(signal || '').trim().toUpperCase();
  return SIGNAL_LABELS[key] || key.replaceAll('_', ' ');
}

export function formatCodingDuration(durationMs) {
  const ms = Number(durationMs);
  if (!Number.isFinite(ms) || ms <= 0) return '—';
  const totalSec = Math.round(ms / 1000);
  if (totalSec < 60) return `${totalSec}s`;
  const mins = Math.floor(totalSec / 60);
  const secs = totalSec % 60;
  return secs > 0 ? `${mins}m ${secs}s` : `${mins}m`;
}

export function getIntegrityLevelMeta(level, score = null) {
  const normalized = String(level || (score != null ? (score >= 65 ? 'HIGH' : score >= 30 ? 'MODERATE' : 'LOW') : 'UNKNOWN')).toUpperCase();
  if (normalized === 'HIGH') {
    return {
      key: 'HIGH',
      label: 'High Risk',
      classes: 'border-danger/30 bg-danger-muted text-danger',
    };
  }
  if (normalized === 'MODERATE') {
    return {
      key: 'MODERATE',
      label: 'Moderate Risk',
      classes: 'border-warning/30 bg-warning-muted text-warning',
    };
  }
  if (normalized === 'LOW') {
    return {
      key: 'LOW',
      label: 'Organic',
      classes: 'border-success/30 bg-success-muted text-success',
    };
  }
  return {
    key: 'UNKNOWN',
    label: 'No Telemetry',
    classes: 'border-border-subtle bg-surface text-text-muted',
  };
}

export function escapeCsvCell(value) {
  const raw = String(value ?? '');
  const safe = /^[=+\-@\t\r]/.test(raw) ? `'${raw}` : raw;
  return `"${safe.replaceAll('"', '""')}"`;
}
