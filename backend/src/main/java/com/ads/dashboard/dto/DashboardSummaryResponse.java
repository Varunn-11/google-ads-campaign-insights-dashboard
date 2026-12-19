package com.ads.dashboard.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DashboardSummaryResponse(
    LocalDate startDate,
    LocalDate endDate,
    boolean demoData,
    String accountMode,
    String activeAccountName,
    Instant lastSyncedAt,
    KpiMetrics kpis,
    KpiDeltas comparisonDeltas
) {
    public record KpiMetrics(
        long totalImpressions,
        long totalClicks,
        BigDecimal totalConversions,
        BigDecimal totalCost,
        BigDecimal totalConversionValue,
        BigDecimal averageCtr,
        BigDecimal averageCpc,
        BigDecimal conversionRate,
        BigDecimal costPerConversion,
        BigDecimal roas,
        boolean roasAvailable
    ) {}

    public record KpiDeltas(
        BigDecimal impressionsDeltaPct,
        BigDecimal clicksDeltaPct,
        BigDecimal conversionsDeltaPct,
        BigDecimal costDeltaPct,
        BigDecimal ctrDeltaPct,
        BigDecimal cpcDeltaPct,
        BigDecimal conversionRateDeltaPct,
        BigDecimal roasDeltaPct
    ) {}
}
