import React, { useCallback, useEffect, useState } from 'react';
import AppLayout from '../../components/Layout/AppLayout';
import DateFilter from '../../components/DateFilter/DateFilter';
import PerformanceLineChart from '../../components/Charts/PerformanceLineChart';
import CampaignClicksBarChart from '../../components/Charts/CampaignClicksBarChart';
import BudgetDistributionPieChart from '../../components/Charts/BudgetDistributionPieChart';
import ImpressionsClicksAreaChart from '../../components/Charts/ImpressionsClicksAreaChart';
import CtrCpcComparisonChart from '../../components/Charts/CtrCpcComparisonChart';
import ConversionsPerformanceChart from '../../components/Charts/ConversionsPerformanceChart';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { useDashboardFilters } from '../../hooks/useDashboardFilters';
import { dashboardService } from '../../services/dashboardService';
import { googleAdsService } from '../../services/googleAdsService';
import { extractApiErrorMessage } from '../../utils/formatters';

export default function Analytics() {
  const filters = useDashboardFilters(30);
  const [accounts, setAccounts] = useState([]);
  const [performance, setPerformance] = useState([]);
  const [comparison, setComparison] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadAnalytics = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const perfParams = {
        startDate: filters.startDate,
        endDate: filters.endDate,
      };
      if (filters.accountId) perfParams.accountId = filters.accountId;
      if (filters.campaignId) perfParams.campaignId = filters.campaignId;

      const compParams = {
        startDate: filters.startDate,
        endDate: filters.endDate,
      };
      if (filters.accountId) compParams.accountId = filters.accountId;

      const [accData, perfData, compData] = await Promise.all([
        googleAdsService.listAccounts(),
        dashboardService.getPerformance(perfParams),
        dashboardService.getComparison(compParams),
      ]);
      setAccounts(accData);
      setPerformance(perfData);
      setComparison(compData);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Unable to load analytics charts.'));
    } finally {
      setLoading(false);
    }
  }, [filters.accountId, filters.campaignId, filters.endDate, filters.startDate]);

  useEffect(() => {
    loadAnalytics();
  }, [loadAnalytics]);

  return (
    <AppLayout title="Visual Analytics">
      <ErrorMessage message={error} onRetry={loadAnalytics} />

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

      {loading && !performance.length && !comparison.length ? (
        <LoadingSpinner />
      ) : (
        <div className="row g-4">
          <div className="col-12 col-lg-6">
            <div className="surface-card h-100">
              <h3 className="h6 fw-semibold mb-1">1. Campaign Performance Over Time</h3>
              <p className="small text-secondary mb-3">Daily clicks vs advertising cost trend</p>
              <PerformanceLineChart data={performance} loading={loading} />
            </div>
          </div>

          <div className="col-12 col-lg-6">
            <div className="surface-card h-100">
              <h3 className="h6 fw-semibold mb-1">2. Campaign-Wise Clicks & Conversions</h3>
              <p className="small text-secondary mb-3">Side-by-side volume across active campaigns</p>
              <CampaignClicksBarChart data={comparison} loading={loading} />
            </div>
          </div>

          <div className="col-12 col-lg-6">
            <div className="surface-card h-100">
              <h3 className="h6 fw-semibold mb-1">3. Campaign Budget Distribution</h3>
              <p className="small text-secondary mb-3">Share of daily budget allocated per campaign</p>
              <BudgetDistributionPieChart data={comparison} loading={loading} />
            </div>
          </div>

          <div className="col-12 col-lg-6">
            <div className="surface-card h-100">
              <h3 className="h6 fw-semibold mb-1">4. Impressions & Clicks Over Time</h3>
              <p className="small text-secondary mb-3">Reach and click engagement curve</p>
              <ImpressionsClicksAreaChart data={performance} loading={loading} />
            </div>
          </div>

          <div className="col-12 col-lg-6">
            <div className="surface-card h-100">
              <h3 className="h6 fw-semibold mb-1">5. Campaign CTR & CPC Comparison</h3>
              <p className="small text-secondary mb-3">Click-through efficiency vs cost per click</p>
              <CtrCpcComparisonChart data={comparison} loading={loading} />
            </div>
          </div>

          <div className="col-12 col-lg-6">
            <div className="surface-card h-100">
              <h3 className="h6 fw-semibold mb-1">6. Conversions Over Time</h3>
              <p className="small text-secondary mb-3">Daily conversion velocity across selected dates</p>
              <ConversionsPerformanceChart data={performance} loading={loading} />
            </div>
          </div>
        </div>
      )}
    </AppLayout>
  );
}
