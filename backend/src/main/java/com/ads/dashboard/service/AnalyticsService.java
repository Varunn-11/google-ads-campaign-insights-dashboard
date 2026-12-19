package com.ads.dashboard.service;

import com.ads.dashboard.dto.DashboardSummaryResponse;
import com.ads.dashboard.dto.PerformancePointDto;
import com.ads.dashboard.entity.CampaignMetrics;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
public class AnalyticsService {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public DashboardSummaryResponse.KpiMetrics computeAggregateKpis(List<CampaignMetrics> metricsList) {
        long totalImpressions = 0L;
        long totalClicks = 0L;
        BigDecimal totalConversions = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalConversionValue = BigDecimal.ZERO;
        boolean hasConversionValue = false;

        for (CampaignMetrics m : metricsList) {
            totalImpressions += m.getImpressions() != null ? m.getImpressions() : 0L;
            totalClicks += m.getClicks() != null ? m.getClicks() : 0L;
            if (m.getConversions() != null) {
                totalConversions = totalConversions.add(m.getConversions());
            }
            if (m.getCost() != null) {
                totalCost = totalCost.add(m.getCost());
            }
            if (m.getConversionValue() != null) {
                hasConversionValue = true;
                totalConversionValue = totalConversionValue.add(m.getConversionValue());
            }
        }

        totalConversions = totalConversions.setScale(2, RoundingMode.HALF_UP);
        totalCost = totalCost.setScale(2, RoundingMode.HALF_UP);
        BigDecimal normalizedConvValue = hasConversionValue
            ? totalConversionValue.setScale(2, RoundingMode.HALF_UP)
            : null;

        BigDecimal averageCtr = calculateCtr(totalClicks, totalImpressions);
        BigDecimal averageCpc = calculateCpc(totalCost, totalClicks);
        BigDecimal conversionRate = calculateConversionRate(totalConversions, totalClicks);
        BigDecimal costPerConversion = calculateCostPerConversion(totalCost, totalConversions);
        BigDecimal roas = calculateRoas(normalizedConvValue, totalCost);
        boolean roasAvailable = roas != null;

        return new DashboardSummaryResponse.KpiMetrics(
            totalImpressions,
            totalClicks,
            totalConversions,
            totalCost,
            normalizedConvValue,
            averageCtr,
            averageCpc,
            conversionRate,
            costPerConversion,
            roas,
            roasAvailable
        );
    }

    public List<PerformancePointDto> computeDailySeries(List<CampaignMetrics> metricsList) {
        Map<LocalDate, List<CampaignMetrics>> groupedByDate = new TreeMap<>();
        for (CampaignMetrics m : metricsList) {
            groupedByDate.computeIfAbsent(m.getReportDate(), k -> new ArrayList<>()).add(m);
        }

        List<PerformancePointDto> result = new ArrayList<>(groupedByDate.size());
        for (Map.Entry<LocalDate, List<CampaignMetrics>> entry : groupedByDate.entrySet()) {
            DashboardSummaryResponse.KpiMetrics dayKpis = computeAggregateKpis(entry.getValue());
            result.add(new PerformancePointDto(
                entry.getKey(),
                dayKpis.totalImpressions(),
                dayKpis.totalClicks(),
                dayKpis.totalConversions(),
                dayKpis.totalCost(),
                dayKpis.totalConversionValue(),
                dayKpis.averageCtr(),
                dayKpis.averageCpc(),
                dayKpis.conversionRate()
            ));
        }
        return result;
    }

    public DashboardSummaryResponse.KpiDeltas computeDeltas(
        DashboardSummaryResponse.KpiMetrics current,
        DashboardSummaryResponse.KpiMetrics previous
    ) {
        return new DashboardSummaryResponse.KpiDeltas(
            percentChange(BigDecimal.valueOf(current.totalImpressions()), BigDecimal.valueOf(previous.totalImpressions())),
            percentChange(BigDecimal.valueOf(current.totalClicks()), BigDecimal.valueOf(previous.totalClicks())),
            percentChange(current.totalConversions(), previous.totalConversions()),
            percentChange(current.totalCost(), previous.totalCost()),
            percentChange(current.averageCtr(), previous.averageCtr()),
            percentChange(current.averageCpc(), previous.averageCpc()),
            percentChange(current.conversionRate(), previous.conversionRate()),
            current.roasAvailable() && previous.roasAvailable()
                ? percentChange(current.roas(), previous.roas())
                : null
        );
    }

    public BigDecimal calculateCtr(long clicks, long impressions) {
        if (impressions <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(clicks)
            .multiply(HUNDRED)
            .divide(BigDecimal.valueOf(impressions), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateCpc(BigDecimal cost, long clicks) {
        if (clicks <= 0 || cost == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return cost.divide(BigDecimal.valueOf(clicks), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateConversionRate(BigDecimal conversions, long clicks) {
        if (clicks <= 0 || conversions == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return conversions
            .multiply(HUNDRED)
            .divide(BigDecimal.valueOf(clicks), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateCostPerConversion(BigDecimal cost, BigDecimal conversions) {
        if (cost == null || conversions == null || conversions.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return cost.divide(conversions, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateRoas(BigDecimal conversionValue, BigDecimal cost) {
        if (conversionValue == null || cost == null
            || cost.compareTo(BigDecimal.ZERO) <= 0
            || conversionValue.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return conversionValue.divide(cost, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal percentChange(BigDecimal current, BigDecimal previous) {
        if (current == null || previous == null || previous.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return current.subtract(previous)
            .multiply(HUNDRED)
            .divide(previous, 2, RoundingMode.HALF_UP);
    }
}
