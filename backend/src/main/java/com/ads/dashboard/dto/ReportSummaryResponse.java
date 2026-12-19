package com.ads.dashboard.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ReportSummaryResponse(
    LocalDate startDate,
    LocalDate endDate,
    boolean demoData,
    Instant generatedAt,
    DashboardSummaryResponse.KpiMetrics overallSummary,
    List<CampaignComparisonDto> campaignBreakdown,
    List<PerformancePointDto> dateWiseBreakdown
) {}
