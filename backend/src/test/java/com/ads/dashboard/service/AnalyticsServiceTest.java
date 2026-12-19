package com.ads.dashboard.service;

import com.ads.dashboard.dto.DashboardSummaryResponse;
import com.ads.dashboard.entity.CampaignMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void computesAggregateKpisFromTotalsNotSimpleAverages() {
        CampaignMetrics m1 = new CampaignMetrics();
        m1.setReportDate(LocalDate.now());
        m1.setImpressions(1000L);
        m1.setClicks(100L);
        m1.setConversions(new BigDecimal("10.00"));
        m1.setCost(new BigDecimal("50.00"));
        m1.setConversionValue(new BigDecimal("250.00"));

        CampaignMetrics m2 = new CampaignMetrics();
        m2.setReportDate(LocalDate.now());
        m2.setImpressions(9000L);
        m2.setClicks(100L);
        m2.setConversions(new BigDecimal("10.00"));
        m2.setCost(new BigDecimal("150.00"));
        m2.setConversionValue(new BigDecimal("350.00"));

        DashboardSummaryResponse.KpiMetrics kpis = analyticsService.computeAggregateKpis(List.of(m1, m2));

        // Aggregate CTR = (200 / 10000) * 100 = 2.00% (not average of 10% and 1.11%)
        assertEquals(10000L, kpis.totalImpressions());
        assertEquals(200L, kpis.totalClicks());
        assertEquals(new BigDecimal("2.00"), kpis.averageCtr());
        assertEquals(new BigDecimal("1.00"), kpis.averageCpc());
        assertEquals(new BigDecimal("10.00"), kpis.conversionRate());
        assertEquals(new BigDecimal("10.00"), kpis.costPerConversion());
        assertTrue(kpis.roasAvailable());
        assertEquals(new BigDecimal("3.00"), kpis.roas());
    }

    @Test
    void handlesDivisionByZeroAndMissingConversionValuesSafely() {
        CampaignMetrics empty = new CampaignMetrics();
        empty.setReportDate(LocalDate.now());
        empty.setImpressions(0L);
        empty.setClicks(0L);
        empty.setConversions(BigDecimal.ZERO);
        empty.setCost(BigDecimal.ZERO);
        empty.setConversionValue(null);

        DashboardSummaryResponse.KpiMetrics kpis = analyticsService.computeAggregateKpis(List.of(empty));

        assertEquals(new BigDecimal("0.00"), kpis.averageCtr());
        assertEquals(new BigDecimal("0.00"), kpis.averageCpc());
        assertEquals(new BigDecimal("0.00"), kpis.conversionRate());
        assertEquals(new BigDecimal("0.00"), kpis.costPerConversion());
        assertFalse(kpis.roasAvailable());
        assertNull(kpis.roas());
    }
}
