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
