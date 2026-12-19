package com.ads.dashboard.service;

import com.ads.dashboard.dto.CampaignComparisonDto;
import com.ads.dashboard.dto.DashboardSummaryResponse;
import com.ads.dashboard.dto.PerformancePointDto;
import com.ads.dashboard.dto.ReportSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReportService {

    private final DashboardService dashboardService;

    public ReportService(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @Transactional(readOnly = true)
    public ReportSummaryResponse getReportSummary(
        Long userId,
        Long accountId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        DashboardSummaryResponse summary = dashboardService.getSummary(userId, accountId, null, startDate, endDate);
        List<CampaignComparisonDto> campaigns = dashboardService.getCampaignComparison(userId, accountId, startDate, endDate);
        List<PerformancePointDto> daily = dashboardService.getPerformanceSeries(userId, accountId, null, startDate, endDate);

        return new ReportSummaryResponse(
            summary.startDate(),
            summary.endDate(),
            summary.demoData(),
            Instant.now(),
            summary.kpis(),
            campaigns,
            daily
        );
    }

    @Transactional(readOnly = true)
    public List<CampaignComparisonDto> getCampaignReport(
        Long userId,
        Long accountId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        return dashboardService.getCampaignComparison(userId, accountId, startDate, endDate);
    }

    @Transactional(readOnly = true)
    public String exportCsv(
        Long userId,
        Long accountId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        ReportSummaryResponse report = getReportSummary(userId, accountId, startDate, endDate);
        StringBuilder csv = new StringBuilder();
        csv.append("# Google Ads Campaign Insights Report (")
           .append(report.demoData() ? "DEMO DATA" : "LIVE GOOGLE ADS DATA")
           .append(")\n");
        csv.append("# Period: ").append(report.startDate()).append(" to ").append(report.endDate()).append("\n");
        csv.append("Campaign ID,Campaign Name,Campaign Type,Status,Daily Budget,Impressions,Clicks,Conversions,Total Cost,CTR (%),CPC,Conversion Rate (%),Cost Per Conversion,ROAS\n");

        for (CampaignComparisonDto row : report.campaignBreakdown()) {
            csv.append(escapeCsv(row.googleCampaignId())).append(',')
               .append(escapeCsv(row.campaignName())).append(',')
               .append(escapeCsv(row.campaignType())).append(',')
               .append(escapeCsv(row.campaignStatus())).append(',')
               .append(row.dailyBudget()).append(',')
               .append(row.impressions()).append(',')
               .append(row.clicks()).append(',')
               .append(row.conversions()).append(',')
               .append(row.cost()).append(',')
               .append(row.ctr()).append(',')
               .append(row.cpc()).append(',')
               .append(row.conversionRate()).append(',')
               .append(row.costPerConversion()).append(',')
               .append(row.roasAvailable() && row.roas() != null ? row.roas() : "N/A")
               .append('\n');
        }
        return csv.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value;
        if (sanitized.startsWith("=") || sanitized.startsWith("+") || sanitized.startsWith("-") || sanitized.startsWith("@")) {
            sanitized = "'" + sanitized;
        }
        if (sanitized.contains(",") || sanitized.contains("\"") || sanitized.contains("\n")) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }
}
