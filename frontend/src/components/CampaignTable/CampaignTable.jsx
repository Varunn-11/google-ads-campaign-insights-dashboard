import React from 'react';
import { Link } from 'react-router-dom';
import { formatCurrency, formatDecimal, formatNumber, formatPercent } from '../../utils/formatters';

export default function CampaignTable({ campaigns = [], loading = false }) {
  if (loading) {
    return (
      <div className="text-center py-4 text-secondary small">
        Loading campaign performance rows...
      </div>
    );
  }

  if (!campaigns.length) {
    return (
      <div className="text-center py-5 text-secondary">
        <div className="fw-medium mb-1">No campaign data available</div>
        <div className="small">
          Adjust your date range or synchronize a Google Ads account to populate metrics.
        </div>
      </div>
    );
  }

  return (
    <div className="table-responsive">
      <table className="ads-table">
        <thead>
          <tr>
            <th>Campaign</th>
            <th>Type</th>
            <th>Status</th>
            <th className="text-end">Daily Budget</th>
            <th className="text-end">Impressions</th>
            <th className="text-end">Clicks</th>
            <th className="text-end">CTR</th>
            <th className="text-end">CPC</th>
            <th className="text-end">Conversions</th>
            <th className="text-end">Cost</th>
            <th className="text-end">ROAS</th>
          </tr>
        </thead>
        <tbody>
          {campaigns.map((c) => (
            <tr key={c.campaignId}>
              <td>
                <Link
                  to={`/campaigns/${c.campaignId}`}
                  className="fw-semibold text-decoration-none text-primary"
                >
                  {c.campaignName}
                </Link>
                <div className="text-muted tabular-nums" style={{ fontSize: '0.75rem' }}>
                  ID {c.googleCampaignId} {c.demoData ? '· DEMO DATA' : '· LIVE'}
                </div>
              </td>
              <td className="text-secondary small">{c.campaignType}</td>
              <td>
                <span
                  className={`small fw-medium ${
                    c.campaignStatus === 'ENABLED' ? 'text-success' : 'text-secondary'
                  }`}
                >
                  {c.campaignStatus}
                </span>
              </td>
              <td className="text-end tabular-nums">{formatCurrency(c.dailyBudget)}</td>
              <td className="text-end tabular-nums">{formatNumber(c.impressions)}</td>
              <td className="text-end tabular-nums">{formatNumber(c.clicks)}</td>
              <td className="text-end tabular-nums">{formatPercent(c.ctr)}</td>
              <td className="text-end tabular-nums">{formatCurrency(c.cpc)}</td>
              <td className="text-end tabular-nums">{formatDecimal(c.conversions)}</td>
              <td className="text-end tabular-nums fw-medium">{formatCurrency(c.cost)}</td>
              <td className="text-end tabular-nums">
                {c.roasAvailable && c.roas !== null ? `${formatDecimal(c.roas)}x` : 'N/A'}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
