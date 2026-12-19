import React from 'react';

export default function DateFilter({
  startDate,
  endDate,
  onStartDateChange,
  onEndDateChange,
  onPreset,
  accounts = [],
  accountId,
  onAccountChange,
  campaigns = [],
  campaignId,
  onCampaignChange,
}) {
  return (
    <div className="surface-card mb-4 no-print">
      <div className="row g-3 align-items-end">
        <div className="col-12 col-md-6 col-xl-3">
          <label className="form-label small fw-medium text-secondary mb-1">
            Google Ads Account
          </label>
          <select
            className="form-select form-select-sm"
            value={accountId}
            onChange={(e) => onAccountChange(e.target.value)}
          >
            <option value="">Default Active Account</option>
            {accounts.map((acc) => (
              <option key={acc.id} value={acc.id}>
                {acc.accountName} ({acc.customerId}) {acc.demoMode ? '[DEMO DATA]' : '[LIVE]'}
              </option>
            ))}
          </select>
        </div>

        {onCampaignChange && (
          <div className="col-12 col-md-6 col-xl-3">
            <label className="form-label small fw-medium text-secondary mb-1">
              Campaign Filter
            </label>
            <select
              className="form-select form-select-sm"
              value={campaignId}
              onChange={(e) => onCampaignChange(e.target.value)}
            >
              <option value="">All Campaigns</option>
              {campaigns.map((c) => (
                <option key={c.campaignId} value={c.campaignId}>
                  {c.campaignName}
                </option>
              ))}
            </select>
          </div>
        )}

        <div className="col-6 col-md-3 col-xl-2">
          <label className="form-label small fw-medium text-secondary mb-1">Start Date</label>
          <input
            type="date"
            className="form-control form-control-sm tabular-nums"
            value={startDate}
            onChange={(e) => onStartDateChange(e.target.value)}
          />
        </div>

        <div className="col-6 col-md-3 col-xl-2">
          <label className="form-label small fw-medium text-secondary mb-1">End Date</label>
          <input
            type="date"
            className="form-control form-control-sm tabular-nums"
            value={endDate}
            onChange={(e) => onEndDateChange(e.target.value)}
          />
        </div>

        <div className="col-12 col-xl-2 d-flex gap-1 justify-content-xl-end">
          <button
            type="button"
            className="btn btn-outline-secondary btn-sm text-nowrap"
            onClick={() => onPreset(7)}
          >
            7D
          </button>
          <button
            type="button"
            className="btn btn-outline-secondary btn-sm text-nowrap"
            onClick={() => onPreset(14)}
          >
            14D
          </button>
          <button
            type="button"
            className="btn btn-outline-secondary btn-sm text-nowrap"
            onClick={() => onPreset(30)}
          >
            30D
          </button>
        </div>
      </div>
    </div>
  );
}
