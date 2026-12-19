import React, { useEffect, useState } from 'react';
import AppLayout from '../../components/Layout/AppLayout';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { useAuth } from '../../context/AuthContext';
import { googleAdsService } from '../../services/googleAdsService';
import { extractApiErrorMessage, formatDateTime } from '../../utils/formatters';

export default function Settings() {
  const { user } = useAuth();
  const [status, setStatus] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    googleAdsService
      .getStatus()
      .then(setStatus)
      .catch((err) => setError(extractApiErrorMessage(err, 'Unable to load settings.')));
  }, []);

  return (
    <AppLayout title="Account Settings">
      <ErrorMessage message={error} />

      <div className="row g-4">
        <div className="col-12 col-lg-6">
          <div className="surface-card h-100">
            <h2 className="h6 fw-bold mb-3">User Profile</h2>
            <dl className="row mb-0 small">
              <dt className="col-sm-4 text-secondary">Full Name</dt>
              <dd className="col-sm-8 fw-medium">{user?.fullName}</dd>

              <dt className="col-sm-4 text-secondary">Email</dt>
              <dd className="col-sm-8">{user?.email}</dd>

              <dt className="col-sm-4 text-secondary">Member Since</dt>
              <dd className="col-sm-8 tabular-nums">{formatDateTime(user?.createdAt)}</dd>

              <dt className="col-sm-4 text-secondary">Authentication</dt>
              <dd className="col-sm-8">Spring Security + BCrypt + JWT</dd>
            </dl>
          </div>
        </div>

        <div className="col-12 col-lg-6">
          <div className="surface-card h-100">
            <h2 className="h6 fw-bold mb-3">Google Ads API Configuration Status</h2>
            {status ? (
              <dl className="row mb-0 small">
                <dt className="col-sm-6 text-secondary">OAuth 2.0 Client Configured</dt>
                <dd className={`col-sm-6 fw-semibold ${status.oauthConfigured ? 'text-success' : 'text-secondary'}`}>
                  {status.oauthConfigured ? 'Configured' : 'Not Configured'}
                </dd>

                <dt className="col-sm-6 text-secondary">Developer Token Configured</dt>
                <dd className={`col-sm-6 fw-semibold ${status.developerTokenConfigured ? 'text-success' : 'text-secondary'}`}>
                  {status.developerTokenConfigured ? 'Configured' : 'Not Configured'}
                </dd>

                <dt className="col-sm-6 text-secondary">Live Mode Readiness</dt>
                <dd className={`col-sm-6 fw-semibold ${status.liveModeReady ? 'text-success' : 'text-warning-emphasis'}`}>
                  {status.liveModeReady ? 'Ready for Live Sync' : 'Demo Mode Active'}
                </dd>

                <dt className="col-sm-6 text-secondary">OAuth Redirect URI</dt>
                <dd className="col-sm-6 text-break tabular-nums">{status.redirectUri}</dd>
              </dl>
            ) : (
              <div className="small text-secondary">Loading backend configuration status...</div>
            )}
          </div>
        </div>
      </div>
    </AppLayout>
  );
}
