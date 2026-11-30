import { AlertOctagon, AlertTriangle, CheckCircle2 } from 'lucide-react';
import { getSimilarityLevel } from '../utils/similarity';

const LEVEL_ICONS = {
  HIGH: AlertOctagon,
  MODERATE: AlertTriangle,
  LOW: CheckCircle2,
};

export default function SimilarityBadge({ similarityPercent }) {
  const value = Number(similarityPercent) || 0;
  const level = getSimilarityLevel(value);
  const Icon = LEVEL_ICONS[level.key] || AlertTriangle;

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-md border px-2.5 py-0.5 text-xs font-semibold tabular-nums ${level.classes}`}
    >
      <Icon className="h-3.5 w-3.5 shrink-0" aria-hidden="true" />
      <span>{value.toFixed(1)}%</span>
      <span className="text-[10px] uppercase opacity-85">({level.label})</span>
    </span>
  );
}
