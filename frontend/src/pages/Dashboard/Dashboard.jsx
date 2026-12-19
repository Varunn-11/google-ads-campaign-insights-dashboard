import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { RefreshCw } from 'lucide-react';
import AppLayout from '../../components/Layout/AppLayout';
import DateFilter from '../../components/DateFilter/DateFilter';
import MetricCard from '../../components/MetricCard/MetricCard';
import PerformanceLineChart from '../../components/Charts/PerformanceLineChart';
import CampaignClicksBarChart from '../../components/Charts/CampaignClicksBarChart';
import CampaignTable from '../../components/CampaignTable/CampaignTable';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { useAuth } from '../../context/AuthContext';
import { useDashboardFilters } from '../../hooks/useDashboardFilters';
import { dashboardService } from '../../services/dashboardService';
import { googleAdsService } from '../../services/googleAdsService';
import {
  extractApiErrorMessage,
  formatCurrency,
  formatDateTime,
  formatDecimal,
  formatNumber,
  formatPercent,
} from '../../utils/formatters';

export default function Dashboard() {
  const { user } = useAuth();
  const filters = useDashboardFilters(30);

  const [accounts, setAccounts] = useState([]);
  const [summary, setSummary] = useState(null);
  const [performance, setPerformance] = useState([]);
  const [comparison, setComparison] = useState([]);
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);
  const [error, setError] = useState('');
  const [syncNotice, setSyncNotice] = useState('');

  const loadDashboard = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const queryParams = {
        startDate: filters.startDate,
        endDate: filters.endDate,
      };
      if (filters.accountId) queryParams.accountId = filters.accountId;
      if (filters.campaignId) queryParams.campaignId = filters.campaignId;

      const compParams = {
        startDate: filters.startDate,
        endDate: filters.endDate,
      };
      if (filters.accountId) compParams.accountId = filters.accountId;

      const [accountsData, summaryData, perfData, compData] = await Promise.all([
        googleAdsService.listAccounts(),
        dashboardService.getSummary(queryParams),
        dashboardService.getPerformance(queryParams),
        dashboardService.getComparison(compParams),
      ]);

      setAccounts(accountsData);
      setSummary(summaryData);
      setPerformance(perfData);
      setComparison(compData);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to load dashboard overview.'));
    } finally {
      setLoading(false);
    }
  }, [filters.accountId, filters.campaignId, filters.startDate, filters.endDate]);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const handleManualSync = async () => {
    const targetAccountId = filters.accountId || accounts[0]?.id;
    if (!targetAccountId) return;
    setSyncing(true);
    setSyncNotice('');
    setError('');
    try {
      const res = await googleAdsService.syncAccount(targetAccountId);
      setSyncNotice(res.message);
      await loadDashboard();
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Synchronization failed.'));
    } finally {
      setSyncing(false);
    }
  };

  const kpis = summary?.kpis;
  const deltas = summary?.comparisonDeltas;

  return (
    <AppLayout
      title="Dashboard Overview"
      action={
        <button
          type="button"
          className="btn btn-primary btn-sm d-inline-flex align-items-center gap-2 text-nowrap"
          onClick={handleManualSync}
          disabled={syncing || !accounts.length}
        >
          <RefreshCw size={14} />
          <span>{syncing ? 'Syncing...' : 'Sync Now'}</span>
        </button>
      }
    >
      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
        <div>
          <h2 className="h5 fw-bold mb-1">Welcome back, {user?.fullName}</h2>
          <div className="text-secondary small d-flex flex-wrap align-items-center gap-2">
            <span>{summary?.activeAccountName || 'Account status loading'}</span>
            <span aria-hidden="true">·</span>
            <span className={summary?.demoData ? 'fw-semibold text-warning-emphasis' : 'fw-semibold text-success'}>
              {summary?.demoData ? 'DEMO DATA' : 'LIVE GOOGLE ADS'}
            </span>
            <span aria-hidden="true">·</span>
            <span className="tabular-nums">Last synced: {formatDateTime(summary?.lastSyncedAt)}</span>
          </div>
        </div>
        <Link to="/google-ads-accounts" className="btn btn-outline-secondary btn-sm text-nowrap">
          Manage Accounts
        </Link>
      </div>

      {syncNotice && (
        <div className="alert alert-success py-2 px-3 small mb-3" role="status">
          {syncNotice}
        </div>
      )}

      <ErrorMessage message={error} onRetry={loadDashboard} />

      <DateFilter
        startDate={filters.startDate}
        endDate={filters.endDate}
        onStartDateChange={filters.setStartDate}
        onEndDateChange={filters.setEndDate}
        onPreset={filters.applyPreset}
        accounts={accounts}
        accountId={filters.accountId}
        onAccountChange={(val) => {
          filters.setAccountId(val);
          filters.setCampaignId('');
        }}
        campaigns={comparison}
        campaignId={filters.campaignId}
        onCampaignChange={filters.setCampaignId}
      />

      {loading && !summary ? (
        <LoadingSpinner />
      ) : (
        <>
          <div className="row g-3 mb-4">
            <div className="col-6 col-md-4 col-xl">
              <MetricCard
                label="Total Impressions"
                value={formatNumber(kpis?.totalImpressions)}
                deltaPct={deltas?.impressionsDeltaPct}
              />
            </div>
            <div className="col-6 col-md-4 col-xl">
              <MetricCard
                label="Total Clicks"
                value={formatNumber(kpis?.totalClicks)}
                deltaPct={deltas?.clicksDeltaPct}
              />
            </div>
            <div className="col-6 col-md-4 col-xl">
              <MetricCard
                label="Total Conversions"
                value={formatDecimal(kpis?.totalConversions)}
                deltaPct={deltas?.conversionsDeltaPct}
              />
            </div>
            <div className="col-6 col-md-4 col-xl">
              <MetricCard
                label="Total Ad Cost"
                value={formatCurrency(kpis?.totalCost)}
                deltaPct={deltas?.costDeltaPct}
                invertDeltaColor
              />
            </div>
            <div className="col-6 col-md-4 col-xl">
              <MetricCard
                label="Average CTR"
                value={formatPercent(kpis?.averageCtr)}
                deltaPct={deltas?.ctrDeltaPct}
              />
            </div>
          </div>

          <div className="row g-3 mb-4">
            <div className="col-6 col-md-3">
              <MetricCard
                label="Average CPC"
                value={formatCurrency(kpis?.averageCpc)}
                deltaPct={deltas?.cpcDeltaPct}
                invertDeltaColor
              />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard
                label="Conversion Rate"
                value={formatPercent(kpis?.conversionRate)}
                deltaPct={deltas?.conversionRateDeltaPct}
              />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard
                label="Cost / Conversion"
                value={formatCurrency(kpis?.costPerConversion)}
                helperText="Aggregate cost / conversions"
              />
            </div>
            <div className="col-6 col-md-3">
              <MetricCard
                label="ROAS"
                value={kpis?.roasAvailable && kpis?.roas !== null ? `${formatDecimal(kpis.roas)}x` : 'N/A'}
                deltaPct={deltas?.roasDeltaPct}
                helperText={kpis?.roasAvailable ? 'Conversion value / cost' : 'Conversion value unavailable'}
              />
            </div>
          </div>

          <div className="row g-4 mb-4">
            <div className="col-12 col-lg-7">
              <div className="surface-card h-100">
                <div className="d-flex justify-content-between align-items-center mb-3">
                  <div>
                    <h3 className="h6 fw-semibold mb-0">Campaign Performance Over Time</h3>
                    <div className="small text-secondary">Daily clicks and advertising expenditure</div>
                  </div>
                </div>
                <PerformanceLineChart data={performance} loading={loading} />
              </div>
            </div>

            <div className="col-12 col-lg-5">
              <div className="surface-card h-100">
                <div className="mb-3">
                  <h3 className="h6 fw-semibold mb-0">Campaign Comparison</h3>
                  <div className="small text-secondary">Clicks and conversions by campaign</div>
                </div>
                <CampaignClicksBarChart data={comparison} loading={loading} />
              </div>
            </div>
          </div>

          <div className="surface-card">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <div>
                <h3 className="h6 fw-semibold mb-0">Campaign Performance Breakdown</h3>
                <div className="small text-secondary">
                  Select any campaign to inspect daily historical metrics
                </div>
              </div>
              <Link to="/campaigns" className="btn btn-sm btn-outline-primary text-nowrap">
                View All Campaigns
              </Link>
            </div>
            <CampaignTable campaigns={comparison} loading={loading} />
          </div>
        </>
      )}
    </AppLayout>
  );
}
