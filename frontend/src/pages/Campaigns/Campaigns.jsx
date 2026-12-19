import React, { useCallback, useEffect, useState } from 'react';
import { Search } from 'lucide-react';
import AppLayout from '../../components/Layout/AppLayout';
import CampaignTable from '../../components/CampaignTable/CampaignTable';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { useDashboardFilters } from '../../hooks/useDashboardFilters';
import { campaignService } from '../../services/campaignService';
import { googleAdsService } from '../../services/googleAdsService';
import { extractApiErrorMessage } from '../../utils/formatters';

export default function Campaigns() {
  const filters = useDashboardFilters(30);

  const [accounts, setAccounts] = useState([]);
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState('');
  const [sortBy, setSortBy] = useState('cost');
  const [sortDir, setSortDir] = useState('desc');
  const [page, setPage] = useState(0);
  const [pagedResult, setPagedResult] = useState({ items: [], totalItems: 0, totalPages: 0 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadCampaigns = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = {
        startDate: filters.startDate,
        endDate: filters.endDate,
        sortBy,
        sortDir,
        page,
        size: 10,
      };
      if (filters.accountId) params.accountId = filters.accountId;
      if (status) params.status = status;
      if (search.trim()) params.search = search.trim();

      const [accountList, campaignsPage] = await Promise.all([
        googleAdsService.listAccounts(),
        campaignService.listCampaigns(params),
      ]);
      setAccounts(accountList);
      setPagedResult(campaignsPage);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to load campaigns.'));
    } finally {
      setLoading(false);
    }
  }, [filters.accountId, filters.startDate, filters.endDate, page, search, sortBy, sortDir, status]);

  useEffect(() => {
    loadCampaigns();
  }, [loadCampaigns]);

  return (
    <AppLayout title="Campaign Management">
      <ErrorMessage message={error} onRetry={loadCampaigns} />

      <div className="surface-card mb-4">
        <div className="row g-3 align-items-end">
          <div className="col-12 col-md-4 col-lg-3">
            <label className="form-label small fw-medium text-secondary mb-1">Search Campaigns</label>
            <div className="input-group input-group-sm">
              <span className="input-group-text bg-white">
                <Search size={14} />
              </span>
              <input
                type="text"
                className="form-control"
                placeholder="Campaign name or ID..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>

          <div className="col-6 col-md-4 col-lg-2">
            <label className="form-label small fw-medium text-secondary mb-1">Status</label>
            <select
              className="form-select form-select-sm"
              value={status}
              onChange={(e) => {
                setStatus(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Statuses</option>
              <option value="ENABLED">ENABLED</option>
              <option value="PAUSED">PAUSED</option>
            </select>
          </div>

          <div className="col-6 col-md-4 col-lg-2">
            <label className="form-label small fw-medium text-secondary mb-1">Account</label>
            <select
              className="form-select form-select-sm"
              value={filters.accountId}
              onChange={(e) => {
                filters.setAccountId(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Accounts</option>
              {accounts.map((a) => (
                <option key={a.id} value={a.id}>
                  {a.accountName} {a.demoMode ? '[DEMO]' : '[LIVE]'}
                </option>
              ))}
            </select>
          </div>

          <div className="col-6 col-md-4 col-lg-2">
            <label className="form-label small fw-medium text-secondary mb-1">Sort By</label>
            <select
              className="form-select form-select-sm"
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value)}
            >
              <option value="cost">Total Cost</option>
              <option value="clicks">Clicks</option>
              <option value="impressions">Impressions</option>
              <option value="conversions">Conversions</option>
              <option value="ctr">CTR</option>
              <option value="cpc">CPC</option>
              <option value="dailyBudget">Daily Budget</option>
              <option value="name">Campaign Name</option>
            </select>
          </div>

          <div className="col-6 col-md-4 col-lg-1">
            <label className="form-label small fw-medium text-secondary mb-1">Order</label>
            <select
              className="form-select form-select-sm"
              value={sortDir}
              onChange={(e) => setSortDir(e.target.value)}
            >
              <option value="desc">Desc</option>
              <option value="asc">Asc</option>
            </select>
          </div>

          <div className="col-12 col-md-4 col-lg-2">
            <label className="form-label small fw-medium text-secondary mb-1">Start Date</label>
            <input
              type="date"
              className="form-control form-control-sm tabular-nums"
              value={filters.startDate}
              onChange={(e) => filters.setStartDate(e.target.value)}
            />
          </div>
        </div>
      </div>

      <div className="surface-card">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <div className="small text-secondary tabular-nums">
            Showing {pagedResult.items?.length || 0} of {pagedResult.totalItems || 0} campaigns
          </div>
        </div>

        <CampaignTable campaigns={pagedResult.items || []} loading={loading} />

        {pagedResult.totalPages > 1 && (
          <div className="d-flex justify-content-between align-items-center mt-3 pt-3 border-top">
            <span className="small text-secondary tabular-nums">
              Page {page + 1} of {pagedResult.totalPages}
            </span>
            <div className="btn-group btn-group-sm">
              <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={page === 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                Previous
              </button>
              <button
                type="button"
                className="btn btn-outline-secondary"
                disabled={page + 1 >= pagedResult.totalPages}
                onClick={() => setPage((p) => p + 1)}
              >
                Next
              </button>
            </div>
          </div>
        )}
      </div>
    </AppLayout>
  );
}
