package com.ads.dashboard.service;

import com.ads.dashboard.dto.CampaignComparisonDto;
import com.ads.dashboard.dto.CampaignDetailsResponse;
import com.ads.dashboard.dto.DashboardSummaryResponse;
import com.ads.dashboard.dto.IntegrationStatusResponse;
import com.ads.dashboard.dto.PerformancePointDto;
import com.ads.dashboard.entity.Campaign;
import com.ads.dashboard.entity.CampaignMetrics;
import com.ads.dashboard.exception.ResourceNotFoundException;
import com.ads.dashboard.repository.CampaignMetricsRepository;
import com.ads.dashboard.repository.CampaignRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final CampaignMetricsRepository metricsRepository;
    private final AnalyticsService analyticsService;

    public CampaignService(
        CampaignRepository campaignRepository,
        CampaignMetricsRepository metricsRepository,
        AnalyticsService analyticsService
    ) {
        this.campaignRepository = campaignRepository;
        this.metricsRepository = metricsRepository;
        this.analyticsService = analyticsService;
    }

    @Transactional(readOnly = true)
    public IntegrationStatusResponse.PagedResponse<CampaignComparisonDto> getCampaigns(
        Long userId,
        Long accountId,
        String status,
        String search,
        LocalDate startDate,
        LocalDate endDate,
        String sortBy,
        String sortDir,
        int page,
        int size
    ) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);

        List<Campaign> campaigns = campaignRepository.findFilteredCampaigns(userId, accountId, status, search);
        List<CampaignComparisonDto> mapped = campaigns.stream().map(c -> {
            List<CampaignMetrics> metrics = metricsRepository.findByCampaignIdAndDateRange(
                c.getId(), effectiveStart, effectiveEnd
            );
            DashboardSummaryResponse.KpiMetrics kpis = analyticsService.computeAggregateKpis(metrics);
            return new CampaignComparisonDto(
                c.getId(),
                c.getGoogleCampaignId(),
                c.getCampaignName(),
                c.getCampaignType(),
                c.getCampaignStatus(),
                c.getDailyBudget(),
                kpis.totalImpressions(),
                kpis.totalClicks(),
                kpis.totalConversions(),
                kpis.totalCost(),
                kpis.totalConversionValue(),
                kpis.averageCtr(),
                kpis.averageCpc(),
                kpis.conversionRate(),
                kpis.costPerConversion(),
                kpis.roas(),
                kpis.roasAvailable(),
                c.getGoogleAccount().isDemoAccount()
            );
        }).sorted(buildComparator(sortBy, sortDir)).toList();

        int safePage = Math.max(0, page);
        int safeSize = Math.max(1, Math.min(100, size));
        int fromIdx = Math.min(safePage * safeSize, mapped.size());
        int toIdx = Math.min(fromIdx + safeSize, mapped.size());
        int totalPages = (int) Math.ceil((double) mapped.size() / safeSize);

        return new IntegrationStatusResponse.PagedResponse<>(
            mapped.subList(fromIdx, toIdx),
            safePage,
            safeSize,
            mapped.size(),
            totalPages
        );
    }

    @Transactional(readOnly = true)
    public CampaignDetailsResponse getCampaignDetails(
        Long userId,
        Long campaignId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);

        Campaign campaign = campaignRepository.findByIdAndUserId(campaignId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Campaign not found."));

        List<CampaignMetrics> metrics = metricsRepository.findByCampaignIdAndDateRange(
            campaignId, effectiveStart, effectiveEnd
        );
        DashboardSummaryResponse.KpiMetrics summary = analyticsService.computeAggregateKpis(metrics);
        List<PerformancePointDto> series = analyticsService.computeDailySeries(metrics);

        return new CampaignDetailsResponse(
            campaign.getId(),
            campaign.getGoogleCampaignId(),
            campaign.getCampaignName(),
            campaign.getCampaignType(),
            campaign.getCampaignStatus(),
            campaign.getDailyBudget(),
            campaign.getGoogleAccount().getId(),
            campaign.getGoogleAccount().getAccountName(),
            campaign.getGoogleAccount().isDemoAccount(),
            campaign.getCreatedAt(),
            campaign.getUpdatedAt(),
            summary,
            series
        );
    }

    @Transactional(readOnly = true)
    public List<PerformancePointDto> getCampaignMetrics(
        Long userId,
        Long campaignId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);

        campaignRepository.findByIdAndUserId(campaignId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Campaign not found."));

        List<CampaignMetrics> metrics = metricsRepository.findByCampaignIdAndDateRange(
            campaignId, effectiveStart, effectiveEnd
        );
        return analyticsService.computeDailySeries(metrics);
    }

    private Comparator<CampaignComparisonDto> buildComparator(String sortBy, String sortDir) {
        Comparator<CampaignComparisonDto> comparator = switch (sortBy != null ? sortBy : "cost") {
            case "name" -> Comparator.comparing(CampaignComparisonDto::campaignName, String.CASE_INSENSITIVE_ORDER);
            case "impressions" -> Comparator.comparingLong(CampaignComparisonDto::impressions);
            case "clicks" -> Comparator.comparingLong(CampaignComparisonDto::clicks);
            case "conversions" -> Comparator.comparing(CampaignComparisonDto::conversions);
            case "ctr" -> Comparator.comparing(CampaignComparisonDto::ctr);
            case "cpc" -> Comparator.comparing(CampaignComparisonDto::cpc);
            case "dailyBudget" -> Comparator.comparing(CampaignComparisonDto::dailyBudget);
            default -> Comparator.comparing(CampaignComparisonDto::cost);
        };
        if (!"asc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        }
        return comparator;
    }
}
