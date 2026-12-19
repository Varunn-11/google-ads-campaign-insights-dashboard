import React from 'react';
import { ArrowDownRight, ArrowUpRight } from 'lucide-react';

export default function MetricCard({
  label,
  value,
  deltaPct,
  invertDeltaColor = false,
  helperText,
}) {
  const hasDelta = deltaPct !== null && deltaPct !== undefined;
  const numericDelta = hasDelta ? Number(deltaPct) : 0;
  const isPositive = numericDelta > 0;
  const isNegative = numericDelta < 0;

  let deltaClass = 'text-secondary';
  if (hasDelta && numericDelta !== 0) {
    const favorable = invertDeltaColor ? isNegative : isPositive;
    deltaClass = favorable ? 'text-success' : 'text-danger';
  }

  return (
    <div className="kpi-card d-flex flex-column justify-content-between">
      <div>
        <div className="kpi-label">{label}</div>
        <div className="kpi-value tabular-nums">{value}</div>
      </div>

      <div className="mt-2 pt-1 d-flex align-items-center justify-content-between gap-2" style={{ fontSize: '0.75rem' }}>
        {hasDelta ? (
          <span className={`d-inline-flex align-items-center gap-1 fw-medium tabular-nums ${deltaClass}`}>
            {isPositive && <ArrowUpRight size={13} />}
            {isNegative && <ArrowDownRight size={13} />}
            {numericDelta > 0 ? `+${numericDelta.toFixed(1)}%` : `${numericDelta.toFixed(1)}%`}
            <span className="text-muted fw-normal">vs prev period</span>
          </span>
        ) : (
          <span className="text-muted">{helperText || 'Period total'}</span>
        )}
      </div>
    </div>
  );
}
