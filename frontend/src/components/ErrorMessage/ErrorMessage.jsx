import React from 'react';
import { AlertCircle } from 'lucide-react';

export default function ErrorMessage({ message, onRetry }) {
  if (!message) return null;

  return (
    <div
      className="alert alert-danger d-flex align-items-start justify-content-between gap-3 border mb-4"
      role="alert"
    >
      <div className="d-flex align-items-start gap-2">
        <AlertCircle size={18} className="mt-1 flex-shrink-0" />
        <div>
          <div className="fw-semibold small">Request Error</div>
          <div className="small">{message}</div>
        </div>
      </div>
      {onRetry && (
        <button
          type="button"
          className="btn btn-sm btn-outline-danger text-nowrap"
          onClick={onRetry}
        >
          Retry
        </button>
      )}
    </div>
  );
}
