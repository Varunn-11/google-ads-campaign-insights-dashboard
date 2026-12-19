import React, { useCallback, useEffect, useState } from 'react';
import { Link2, RefreshCw, Trash2 } from 'lucide-react';
import AppLayout from '../../components/Layout/AppLayout';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { googleAdsService } from '../../services/googleAdsService';
import { extractApiErrorMessage, formatDateTime } from '../../utils/formatters';

export default function GoogleAdsAccounts() {
  const [accounts, setAccounts] = useState([]);
  const [syncHistory, setSyncHistory] = useState([]);
  const [integrationStatus, setIntegrationStatus] = useState(null);
  const [customerId, setCustomerId] = useState('');
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [syncingAccountId, setSyncingAccountId] = useState(null);
  const [notice, setNotice] = useState('');
  const [error, setError] = useState('');

  const loadData = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [statusData, accountsData, historyData] = await Promise.all([
        googleAdsService.getStatus(),
        googleAdsService.listAccounts(),
        googleAdsService.getSyncHistory(),
      ]);
      setIntegrationStatus(statusData);
      setAccounts(accountsData);
      setSyncHistory(historyData);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to load Google Ads account settings.'));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleConnectGoogleAds = async (e) => {
    e.preventDefault();
    setError('');
    setNotice('');
    setSubmitting(true);
    try {
      const { authorizationUrl } = await googleAdsService.getConnectUrl(customerId);
      if (authorizationUrl && authorizationUrl.startsWith('https://accounts.google.com/')) {
        window.location.assign(authorizationUrl);
      } else {
        setError('Invalid OAuth authorization URL returned by backend.');
      }
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to start Google OAuth 2.0 flow.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleEnableDemo = async () => {
    setError('');
    setNotice('');
    setSubmitting(true);
    try {
      const acc = await googleAdsService.enableDemoAccount();
      setNotice(`Demo Mode account ready: ${acc.accountName} (${acc.customerId}).`);
      await loadData();
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to enable Demo account.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleSync = async (accountId) => {
    setError('');
    setNotice('');
    setSyncingAccountId(accountId);
    try {
      const res = await googleAdsService.syncAccount(accountId);
      setNotice(res.message);
      await loadData();
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Synchronization failed.'));
      await loadData();
    } finally {
      setSyncingAccountId(null);
    }
  };

  const handleDisconnect = async (accountId) => {
    setError('');
    setNotice('');
    try {
      await googleAdsService.disconnectAccount(accountId);
      setNotice('Account disconnected and removed.');
      await loadData();
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to disconnect account.'));
    }
  };

  return (
    <AppLayout title="Google Ads Accounts & Sync">
      {notice && (
        <div className="alert alert-success py-2 px-3 small mb-4" role="status">
          {notice}
        </div>
      )}

      <ErrorMessage message={error} onRetry={loadData} />

      <div className="row g-4 mb-4">
        <div className="col-12 col-lg-7">
          <div className="surface-card h-100">
            <h2 className="h6 fw-bold mb-1">Connect Live Google Ads Account (OAuth 2.0)</h2>
            <p className="small text-secondary mb-3">
              Authorize read-only access to your Google Ads campaigns using OAuth 2.0 and your Developer Token.
            </p>

            {integrationStatus && !integrationStatus.liveModeReady && (
              <div className="alert alert-warning py-2 px-3 small mb-3">
                Live Google Ads OAuth credentials are not configured in backend environment variables
                (<code>GOOGLE_ADS_CLIENT_ID</code>, <code>GOOGLE_ADS_CLIENT_SECRET</code>,{' '}
                <code>GOOGLE_ADS_DEVELOPER_TOKEN</code>). Use Demo Mode below or configure credentials per README.md.
              </div>
            )}

            <form onSubmit={handleConnectGoogleAds} className="row g-2 align-items-end">
              <div className="col-12 col-sm-7">
                <label className="form-label small fw-medium mb-1">Google Ads Customer ID</label>
                <input
                  type="text"
                  className="form-control form-control-sm tabular-nums"
                  placeholder="e.g. 123-456-7890"
                  value={customerId}
                  onChange={(e) => setCustomerId(e.target.value)}
                  required
                />
              </div>
              <div className="col-12 col-sm-5">
                <button
                  type="submit"
                  className="btn btn-primary btn-sm w-100 d-inline-flex align-items-center justify-content-center gap-2 text-nowrap"
                  disabled={submitting}
                >
                  <Link2 size={14} />
                  <span>Connect Google Ads</span>
                </button>
              </div>
            </form>
          </div>
        </div>

        <div className="col-12 col-lg-5">
          <div className="surface-card h-100 d-flex flex-column justify-content-between">
            <div>
              <h2 className="h6 fw-bold mb-1">Demo Mode (MySQL Sample Dataset)</h2>
              <p className="small text-secondary mb-3">
                Provisions 6 realistic sample campaigns with 35 days of daily metrics stored in MySQL. All demo metrics are explicitly labeled <strong>DEMO DATA</strong>.
              </p>
            </div>
            <button
              type="button"
              className="btn btn-outline-primary btn-sm text-nowrap align-self-start"
              onClick={handleEnableDemo}
              disabled={submitting}
            >
              Ensure Demo Account Active
            </button>
          </div>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : (
        <>
          <div className="surface-card mb-4">
            <h3 className="h6 fw-semibold mb-3">Connected Accounts</h3>
            {accounts.length === 0 ? (
              <div className="text-center py-4 text-secondary small">
                No accounts connected yet. Enable Demo Mode or connect a Google Ads Customer ID above.
              </div>
            ) : (
              <div className="table-responsive">
                <table className="ads-table">
                  <thead>
                    <tr>
                      <th>Account</th>
                      <th>Customer ID</th>
                      <th>Mode</th>
                      <th>Status</th>
                      <th className="text-end">Campaigns</th>
                      <th>Last Sync</th>
                      <th className="text-end">Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {accounts.map((acc) => (
                      <tr key={acc.id}>
                        <td className="fw-medium">{acc.accountName}</td>
                        <td className="tabular-nums">{acc.customerId}</td>
                        <td className="small fw-semibold">
                          {acc.demoMode ? (
                            <span className="text-warning-emphasis">DEMO DATA</span>
                          ) : (
                            <span className="text-primary">LIVE API</span>
                          )}
                        </td>
                        <td className="small">
                          <span
                            className={
                              acc.connectionStatus === 'ERROR'
                                ? 'text-danger fw-medium'
                                : 'text-success fw-medium'
                            }
                          >
                            {acc.connectionStatus}
                          </span>
                        </td>
                        <td className="text-end tabular-nums">{acc.campaignCount}</td>
                        <td className="small tabular-nums">{formatDateTime(acc.lastSyncedAt)}</td>
                        <td className="text-end">
                          <div className="d-inline-flex gap-2">
                            <button
                              type="button"
                              className="btn btn-outline-primary btn-sm d-inline-flex align-items-center gap-1"
                              onClick={() => handleSync(acc.id)}
                              disabled={syncingAccountId === acc.id}
                            >
                              <RefreshCw size={13} />
                              <span>{syncingAccountId === acc.id ? 'Syncing...' : 'Sync'}</span>
                            </button>
                            <button
                              type="button"
                              className="btn btn-outline-danger btn-sm d-inline-flex align-items-center gap-1"
                              onClick={() => handleDisconnect(acc.id)}
                            >
                              <Trash2 size={13} />
                              <span>Remove</span>
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          <div className="surface-card">
            <h3 className="h6 fw-semibold mb-3">Synchronization History</h3>
            {syncHistory.length === 0 ? (
              <div className="text-center py-4 text-secondary small">No synchronization runs recorded yet.</div>
            ) : (
              <div className="table-responsive">
                <table className="ads-table">
                  <thead>
                    <tr>
                      <th>Account</th>
                      <th>Started</th>
                      <th>Completed</th>
                      <th>Status</th>
                      <th>Details / API Error</th>
                    </tr>
                  </thead>
                  <tbody>
                    {syncHistory.map((item) => (
                      <tr key={item.id}>
                        <td>
                          <div className="fw-medium">{item.accountName}</div>
                          <div className="small text-muted tabular-nums">
                            {item.customerId} · {item.demoMode ? 'DEMO DATA' : 'LIVE'}
                          </div>
                        </td>
                        <td className="small tabular-nums">{formatDateTime(item.syncStartedAt)}</td>
                        <td className="small tabular-nums">{formatDateTime(item.syncCompletedAt)}</td>
                        <td className="small fw-semibold">
                          <span
                            className={
                              item.syncStatus === 'FAILED'
                                ? 'text-danger'
                                : item.syncStatus === 'SUCCESS'
                                ? 'text-success'
                                : 'text-secondary'
                            }
                          >
                            {item.syncStatus}
                          </span>
                        </td>
                        <td className="small text-secondary">{item.errorMessage || 'Completed'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      )}
    </AppLayout>
  );
}
