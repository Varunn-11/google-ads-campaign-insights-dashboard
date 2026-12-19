import React from 'react';

export default function LoadingSpinner({ label = 'Loading campaign analytics...' }) {
  return (
    <div className="d-flex flex-column align-items-center justify-content-center py-5 text-secondary">
      <div className="spinner-border text-primary mb-3" role="status" aria-hidden="true" />
      <div className="small fw-medium">{label}</div>
    </div>
  );
}
