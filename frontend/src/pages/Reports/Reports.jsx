import React, { useCallback, useEffect, useState } from 'react';
import { Download, Printer } from 'lucide-react';
import AppLayout from '../../components/Layout/AppLayout';
import DateFilter from '../../components/DateFilter/DateFilter';
import LoadingSpinner from '../../components/LoadingSpinner/LoadingSpinner';
import ErrorMessage from '../../components/ErrorMessage/ErrorMessage';
import { useDashboardFilters } from '../../hooks/useDashboardFilters';
import { googleAdsService } from '../../services/googleAdsService';
import { reportService } from '../../services/reportService';
import {
  extractApiErrorMessage,
  formatCurrency,
  formatDateTime,
  formatDecimal,
  formatNumber,
  formatPercent,
} from '../../utils/formatters';

export default function Reports() {
  const filters = useDashboardFilters(30);
  const [accounts, setAccounts] = useState([]);
  const [report, setReport] = useState(null);
  const [activeTab, setActiveTab] = useState('overall');
  const [loading, setLoading] = useState(true);
  const [exporting, setExporting] = useState(false);
  const [error, setError] = useState('');

  const loadReports = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const params = {
        startDate: filters.startDate,
        endDate: filters.endDate,
      };
      if (filters.accountId) params.accountId = filters.accountId;

      const [accountList, reportData] = await Promise.all([
        googleAdsService.listAccounts(),
        reportService.getSummaryReport(params),
      ]);
      setAccounts(accountList);
      setReport(reportData);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'Failed to load campaign reports.'));
    } finally {
      setLoading(false);
    }
  }, [filters.accountId, filters.endDate, filters.startDate]);

  useEffect(() => {
    loadReports();
  }, [loadReports]);

  const handleExportCsv = async () => {
    setExporting(true);
    setError('');
    try {
      const params = {
        startDate: filters.startDate,
        endDate: filters.endDate,
      };
      if (filters.accountId) params.accountId = filters.accountId;
      await reportService.downloadCsvReport(params);
    } catch (err) {
      setError(extractApiErrorMessage(err, 'CSV export failed.'));
    } finally {
      setExporting(false);
    }
  };

  const kpis = report?.overallSummary;

  return (
    <AppLayout
      title="Reports & Export"
      action={
        <div className="d-flex gap-2 no-print">
          <button
            type="button"
            className="btn btn-outline-secondary btn-sm d-inline-flex align-items-center gap-1 text-nowrap"
            onClick={() => window.print()}
            disabled={!report}
          >
            <Printer size={14} />
            <span>Print Report</span>
          </button>
          <button
            type="button"
            className="btn btn-primary btn-sm d-inline-flex align-items-center gap-1 text-nowrap"
            onClick={handleExportCsv}
            disabled={exporting || !report}
          >
            <Download size={14} />
            <span>{exporting ? 'Exporting...' : 'Export CSV'}</span>
          </button>
        </div>
      }
    >
      <ErrorMessage message={error} onRetry={loadReports} />

      <DateFilter
        startDate={filters.startDate}
        endDate={filters.endDate}
        onStartDateChange={filters.setStartDate}
        onEndDateChange={filters.setEndDate}
        onPreset={filters.applyPreset}
        accounts={accounts}
        accountId={filters.accountId}
        onAccountChange={filters.setAccountId}
      />

      {loading ? (
        <LoadingSpinner label="Generating report..." />
      ) : report ? (
        <>
          <div className="surface-card mb-4">
            <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-3">
              <div>
                <h2 className="h5 fw-bold mb-1">Google Ads Performance Report</h2>
                <div className="small text-secondary d-flex flex-wrap gap-2">
                  <span className="tabular-nums">
                    Range: {report.startDate} to {report.endDate}
                  </span>
                  <span aria-hidden="true">·</span>
                  <span>{report.demoData ? 'DEMO DATA' : 'LIVE GOOGLE ADS DATA'}</span>
                  <span aria-hidden="true">·</span>
                  <span className="tabular-nums">Generated {formatDateTime(report.generatedAt)}</span>
                </div>
              </div>

              <div className="btn-group btn-group-sm no-print" role="tablist">
                <button
                  type="button"
                  className={`btn ${activeTab === 'overall' ? 'btn-primary' : 'btn-outline-secondary'}`}
                  onClick={() => setActiveTab('overall')}
                >
                  Overall Summary
                </button>
                <button
                  type="button"
                  className={`btn ${activeTab === 'campaigns' ? 'btn-primary' : 'btn-outline-secondary'}`}
                  onClick={() => setActiveTab('campaigns')}
                >
                  Campaign Comparison
                </button>
                <button
                  type="button"
                  className={`btn ${activeTab === 'daily' ? 'btn-primary' : 'btn-outline-secondary'}`}
                  onClick={() => setActiveTab('daily')}
                >
                  Date-Wise
                </button>
                <button
                  type="button"
                  className={`btn ${activeTab === 'cost' ? 'btn-primary' : 'btn-outline-secondary'}`}
                  onClick={() => setActiveTab('cost')}
                >
                  Advertising Cost
                </button>
              </div>
            </div>

            {activeTab === 'overall' && (
              <div className="table-responsive">
                <table className="ads-table">
                  <thead>
                    <tr>
                      <th>Metric</th>
                      <th className="text-end">Value</th>
                      <th>Calculation Formula</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr>
                      <td>Total Impressions</td>
                      <td className="text-end tabular-nums fw-semibold">{formatNumber(kpis?.totalImpressions)}</td>
                      <td className="text-secondary small">Sum of daily impressions</td>
                    </tr>
                    <tr>
                      <td>Total Clicks</td>
                      <td className="text-end tabular-nums fw-semibold">{formatNumber(kpis?.totalClicks)}</td>
                      <td className="text-secondary small">Sum of daily clicks</td>
                    </tr>
                    <tr>
                      <td>Average CTR</td>
                      <td className="text-end tabular-nums fw-semibold">{formatPercent(kpis?.averageCtr)}</td>
                      <td className="text-secondary small">(Total Clicks / Total Impressions) × 100</td>
                    </tr>
                    <tr>
                      <td>Average CPC</td>
                      <td className="text-end tabular-nums fw-semibold">{formatCurrency(kpis?.averageCpc)}</td>
                      <td className="text-secondary small">Total Cost / Total Clicks</td>
                    </tr>
                    <tr>
                      <td>Total Conversions</td>
                      <td className="text-end tabular-nums fw-semibold">{formatDecimal(kpis?.totalConversions)}</td>
                      <td className="text-secondary small">Sum of campaign conversions</td>
                    </tr>
                    <tr>
                      <td>Conversion Rate</td>
                      <td className="text-end tabular-nums fw-semibold">{formatPercent(kpis?.conversionRate)}</td>
                      <td className="text-secondary small">(Total Conversions / Total Clicks) × 100</td>
                    </tr>
                    <tr>
                      <td>Total Advertising Cost</td>
                      <td className="text-end tabular-nums fw-semibold">{formatCurrency(kpis?.totalCost)}</td>
                      <td className="text-secondary small">Sum of campaign spend</td>
                    </tr>
                    <tr>
                      <td>Cost Per Conversion</td>
                      <td className="text-end tabular-nums fw-semibold">{formatCurrency(kpis?.costPerConversion)}</td>
                      <td className="text-secondary small">Total Cost / Total Conversions</td>
                    </tr>
                    <tr>
                      <td>Return on Ad Spend (ROAS)</td>
                      <td className="text-end tabular-nums fw-semibold">
                        {kpis?.roasAvailable && kpis?.roas !== null ? `${formatDecimal(kpis.roas)}x` : 'N/A'}
                      </td>
                      <td className="text-secondary small">Conversion Value / Advertising Cost</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            )}

            {activeTab === 'campaigns' && (
              <div className="table-responsive">
                <table className="ads-table">
                  <thead>
                    <tr>
                      <th>Campaign</th>
                      <th>Type</th>
                      <th>Status</th>
                      <th className="text-end">Impressions</th>
                      <th className="text-end">Clicks</th>
                      <th className="text-end">CTR</th>
                      <th className="text-end">CPC</th>
                      <th className="text-end">Conv. Rate</th>
                      <th className="text-end">Cost</th>
                      <th className="text-end">ROAS</th>
                    </tr>
                  </thead>
                  <tbody>
                    {report.campaignBreakdown.map((c) => (
                      <tr key={c.campaignId}>
                        <td className="fw-medium">{c.campaignName}</td>
                        <td className="text-secondary small">{c.campaignType}</td>
                        <td className="small">{c.campaignStatus}</td>
                        <td className="text-end tabular-nums">{formatNumber(c.impressions)}</td>
                        <td className="text-end tabular-nums">{formatNumber(c.clicks)}</td>
                        <td className="text-end tabular-nums">{formatPercent(c.ctr)}</td>
                        <td className="text-end tabular-nums">{formatCurrency(c.cpc)}</td>
                        <td className="text-end tabular-nums">{formatPercent(c.conversionRate)}</td>
                        <td className="text-end tabular-nums fw-medium">{formatCurrency(c.cost)}</td>
                        <td className="text-end tabular-nums">
                          {c.roasAvailable && c.roas !== null ? `${formatDecimal(c.roas)}x` : 'N/A'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}

            {activeTab === 'daily' && (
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
                    {report.dateWiseBreakdown.map((d) => (
                      <tr key={d.date}>
                        <td className="tabular-nums">{d.date}</td>
                        <td className="text-end tabular-nums">{formatNumber(d.impressions)}</td>
                        <td className="text-end tabular-nums">{formatNumber(d.clicks)}</td>
                        <td className="text-end tabular-nums">{formatPercent(d.ctr)}</td>
                        <td className="text-end tabular-nums">{formatCurrency(d.cpc)}</td>
                        <td className="text-end tabular-nums">{formatDecimal(d.conversions)}</td>
                        <td className="text-end tabular-nums fw-medium">{formatCurrency(d.cost)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}

            {activeTab === 'cost' && (
              <div className="table-responsive">
                <table className="ads-table">
                  <thead>
                    <tr>
                      <th>Campaign</th>
                      <th className="text-end">Daily Budget</th>
                      <th className="text-end">Total Ad Cost</th>
                      <th className="text-end">Average CPC</th>
                      <th className="text-end">Conversions</th>
                      <th className="text-end">Cost / Conversion</th>
                      <th className="text-end">Conversion Value</th>
                      <th className="text-end">ROAS</th>
                    </tr>
                  </thead>
                  <tbody>
                    {report.campaignBreakdown.map((c) => (
                      <tr key={c.campaignId}>
                        <td className="fw-medium">{c.campaignName}</td>
                        <td className="text-end tabular-nums">{formatCurrency(c.dailyBudget)}</td>
                        <td className="text-end tabular-nums fw-semibold">{formatCurrency(c.cost)}</td>
                        <td className="text-end tabular-nums">{formatCurrency(c.cpc)}</td>
                        <td className="text-end tabular-nums">{formatDecimal(c.conversions)}</td>
                        <td className="text-end tabular-nums">{formatCurrency(c.costPerConversion)}</td>
                        <td className="text-end tabular-nums">
                          {c.conversionValue !== null ? formatCurrency(c.conversionValue) : 'N/A'}
                        </td>
                        <td className="text-end tabular-nums">
                          {c.roasAvailable && c.roas !== null ? `${formatDecimal(c.roas)}x` : 'N/A'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </>
      ) : null}
    </AppLayout>
  );
}
