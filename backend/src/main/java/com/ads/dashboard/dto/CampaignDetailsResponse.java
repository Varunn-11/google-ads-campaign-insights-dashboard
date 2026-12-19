package com.ads.dashboard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CampaignDetailsResponse(
    Long id,
    String googleCampaignId,
    String campaignName,
    String campaignType,
    String campaignStatus,
    BigDecimal dailyBudget,
    Long googleAccountId,
    String accountName,
    boolean demoData,
    Instant createdAt,
    Instant updatedAt,
    DashboardSummaryResponse.KpiMetrics summary,
    List<PerformancePointDto> dailyMetrics
) {}
