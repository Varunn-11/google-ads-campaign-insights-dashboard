import React, { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowLeft } from 'lucide-react';
import AppLayout from '../../components/Layout/AppLayout';
import MetricCard from '../../components/MetricCard/MetricCard';
import PerformanceLineChart from '../../components/Charts/PerformanceLineChart';
import ConversionsPerformanceChart from '../../components/Charts/ConversionsPerformanceChart';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { useDashboardFilters } from '../../hooks/useDashboardFilters';
import { campaignService } from '../../services/campaignService';
import {
  extractApiErrorMessage,
  formatCurrency,
  formatDecimal,
  formatNumber,
  formatPercent,
} from '../../utils/formatters';

export default function CampaignDetails() {
  const { id } = useParams();
  const filters = useDashboardFilters(30);
  const [details, setDetails] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadDetails = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await campaignService.getCampaignDetails(id, {
        startDate: filters.startDate,
        endDate: filters.endDate,
      });
      setDetails(data);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to load campaign details.'));
    } finally {
      setLoading(false);
    }
  }, [filters.endDate, filters.startDate, id]);

  useEffect(() => {
    loadDetails();
  }, [loadDetails]);

  return (
    <AppLayout
      title={details ? details.campaignName : 'Campaign Details'}
      action={
        <Link to="/campaigns" className="btn btn-outline-secondary btn-sm d-inline-flex align-items-center gap-1 text-nowrap">
          <ArrowLeft size={14} />
          <span>Back to Campaigns</span>
        </Link>
      }
    >
      <ErrorMessage message={error} onRetry={loadDetails} />

      {loading ? (
        <LoadingSpinner />
      ) : details ? (
        <>
          <div className="surface-card mb-4">
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-3">
              <div>
                <h2 className="h5 fw-bold mb-1">{details.campaignName}</h2>
                <div className="small text-secondary d-flex flex-wrap gap-2">
                  <span className="tabular-nums">Campaign ID: {details.googleCampaignId}</span>
                  <span aria-hidden="true">·</span>
                  <span>{details.campaignType}</span>
                  <span aria-hidden="true">·</span>
                  <span>Status: {details.campaignStatus}</span>
                  <span aria-hidden="true">·</span>
                  <span>{details.demoData ? 'DEMO DATA' : 'LIVE GOOGLE ADS'}</span>
                </div>
              </div>
              <div className="d-flex gap-2">
                <input
                  type="date"
                  className="form-control form-control-sm tabular-nums"
                  value={filters.startDate}
                  onChange={(e) => filters.setStartDate(e.target.value)}
                />
                <input
                  type="date"
                  className="form-control form-control-sm tabular-nums"
                  value={filters.endDate}
                  onChange={(e) => filters.setEndDate(e.target.value)}
                />
              </div>
            </div>
          </div>

          <div className="row g-3 mb-4">
            <div className="col-6 col-md-3">
              <MetricCard label="Impressions" value={formatNumber(details.summary.totalImpressions)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard label="Clicks" value={formatNumber(details.summary.totalClicks)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard label="CTR" value={formatPercent(details.summary.averageCtr)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard label="CPC" value={formatCurrency(details.summary.averageCpc)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard label="Conversions" value={formatDecimal(details.summary.totalConversions)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard label="Conversion Rate" value={formatPercent(details.summary.conversionRate)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard label="Total Cost" value={formatCurrency(details.summary.totalCost)} />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard
                label="ROAS"
                value={
                  details.summary.roasAvailable && details.summary.roas !== null
                    ? `${formatDecimal(details.summary.roas)}x`
                    : 'N/A'
                }
              />
            </div>
          </div>

          <div className="row g-4 mb-4">
            <div className="col-12 col-lg-6">
              <div className="surface-card">
                <h3 className="h6 fw-semibold mb-3">Daily Clicks & Cost</h3>
                <PerformanceLineChart data={details.dailyMetrics} />
              </div>
            </div>
            <div className="col-12 col-lg-6">
              <div className="surface-card">
                <h3 className="h6 fw-semibold mb-3">Daily Conversions</h3>
                <ConversionsPerformanceChart data={details.dailyMetrics} />
              </div>
            </div>
          </div>

          <div className="surface-card">
            <h3 className="h6 fw-semibold mb-3">Historical Daily Metrics</h3>
            <div className="table-responsive">
              <table className="ads-table">
                <thead>
                  <tr>
                    <th>Date</th>
                    <th className="text-end">Impressions</th>
                    <th className="text-end">Clicks</th>
                    <th className="text-end">CTR</th>
                    <th className="text-end">CPC</th>
                    <th className="text-end">Conversions</th>
                    <th className="text-end">Cost</th>
                  </tr>
                </thead>
                <tbody>
                  {details.dailyMetrics.map((row) => (
                    <tr key={row.date}>
                      <td className="tabular-nums">{row.date}</td>
                      <td className="text-end tabular-nums">{formatNumber(row.impressions)}</td>
                      <td className="text-end tabular-nums">{formatNumber(row.clicks)}</td>
                      <td className="text-end tabular-nums">{formatPercent(row.ctr)}</td>
                      <td className="text-end tabular-nums">{formatCurrency(row.cpc)}</td>
                      <td className="text-end tabular-nums">{formatDecimal(row.conversions)}</td>
                      <td className="text-end tabular-nums">{formatCurrency(row.cost)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      ) : null}
    </AppLayout>
  );
}
