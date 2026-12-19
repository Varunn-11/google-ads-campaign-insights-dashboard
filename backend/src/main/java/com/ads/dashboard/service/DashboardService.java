package com.ads.dashboard.service;

import com.ads.dashboard.dto.CampaignComparisonDto;
import com.ads.dashboard.dto.DashboardSummaryResponse;
import com.ads.dashboard.dto.PerformancePointDto;
import com.ads.dashboard.entity.Campaign;
import com.ads.dashboard.entity.CampaignMetrics;
import com.ads.dashboard.entity.GoogleAccount;
import com.ads.dashboard.entity.SyncHistory;
import com.ads.dashboard.exception.ResourceNotFoundException;
import com.ads.dashboard.repository.CampaignMetricsRepository;
import com.ads.dashboard.repository.GoogleAccountRepository;
import com.ads.dashboard.repository.SyncHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class DashboardService {

    private final GoogleAccountRepository googleAccountRepository;
    private final CampaignMetricsRepository metricsRepository;
    private final SyncHistoryRepository syncHistoryRepository;
    private final AnalyticsService analyticsService;

    public DashboardService(
        GoogleAccountRepository googleAccountRepository,
        CampaignMetricsRepository metricsRepository,
        SyncHistoryRepository syncHistoryRepository,
        AnalyticsService analyticsService
    ) {
        this.googleAccountRepository = googleAccountRepository;
        this.metricsRepository = metricsRepository;
        this.syncHistoryRepository = syncHistoryRepository;
        this.analyticsService = analyticsService;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary(
        Long userId,
        Long accountId,
        Long campaignId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);
        if (effectiveStart.isAfter(effectiveEnd)) {
            LocalDate tmp = effectiveStart;
            effectiveStart = effectiveEnd;
            effectiveEnd = tmp;
        }

        GoogleAccount selectedAccount = resolveAccount(userId, accountId);
        Long resolvedAccountId = selectedAccount != null ? selectedAccount.getId() : null;

        List<CampaignMetrics> currentMetrics = metricsRepository.findMetricsForUser(
            userId, resolvedAccountId, campaignId, effectiveStart, effectiveEnd
        );

        long periodDays = ChronoUnit.DAYS.between(effectiveStart, effectiveEnd) + 1;
        LocalDate prevEnd = effectiveStart.minusDays(1);
        LocalDate prevStart = prevEnd.minusDays(Math.max(0, periodDays - 1));

        List<CampaignMetrics> previousMetrics = metricsRepository.findMetricsForUser(
            userId, resolvedAccountId, campaignId, prevStart, prevEnd
        );

        DashboardSummaryResponse.KpiMetrics kpis = analyticsService.computeAggregateKpis(currentMetrics);
        DashboardSummaryResponse.KpiMetrics prevKpis = analyticsService.computeAggregateKpis(previousMetrics);
        DashboardSummaryResponse.KpiDeltas deltas = analyticsService.computeDeltas(kpis, prevKpis);

        Instant lastSyncedAt = syncHistoryRepository.findSuccessfulSyncsByUser(userId, resolvedAccountId)
            .stream()
            .findFirst()
            .map(SyncHistory::getSyncCompletedAt)
            .orElse(null);

        boolean demoData = selectedAccount == null || selectedAccount.isDemoAccount();
        String accountMode = demoData ? "DEMO" : "LIVE";
        String activeAccountName = selectedAccount != null
            ? selectedAccount.getAccountName() + " (" + selectedAccount.getCustomerId() + ")"
            : "No Account Connected";

        return new DashboardSummaryResponse(
            effectiveStart,
            effectiveEnd,
            demoData,
            accountMode,
            activeAccountName,
            lastSyncedAt,
            kpis,
            deltas
        );
    }

    @Transactional(readOnly = true)
    public List<PerformancePointDto> getPerformanceSeries(
        Long userId,
        Long accountId,
        Long campaignId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);
        GoogleAccount selectedAccount = resolveAccount(userId, accountId);
        Long resolvedAccountId = selectedAccount != null ? selectedAccount.getId() : null;

        List<CampaignMetrics> metrics = metricsRepository.findMetricsForUser(
            userId, resolvedAccountId, campaignId, effectiveStart, effectiveEnd
        );
        return analyticsService.computeDailySeries(metrics);
    }

    @Transactional(readOnly = true)
    public List<CampaignComparisonDto> getCampaignComparison(
        Long userId,
        Long accountId,
        LocalDate startDate,
        LocalDate endDate
    ) {
        LocalDate effectiveEnd = endDate != null ? endDate : LocalDate.now();
        LocalDate effectiveStart = startDate != null ? startDate : effectiveEnd.minusDays(29);
        GoogleAccount selectedAccount = resolveAccount(userId, accountId);
        Long resolvedAccountId = selectedAccount != null ? selectedAccount.getId() : null;

        List<CampaignMetrics> metrics = metricsRepository.findMetricsForUser(
            userId, resolvedAccountId, null, effectiveStart, effectiveEnd
        );

        Map<Long, List<CampaignMetrics>> byCampaign = new LinkedHashMap<>();
        Map<Long, Campaign> campaignMap = new LinkedHashMap<>();
        for (CampaignMetrics m : metrics) {
            Campaign c = m.getCampaign();
            campaignMap.putIfAbsent(c.getId(), c);
            byCampaign.computeIfAbsent(c.getId(), k -> new ArrayList<>()).add(m);
        }

        List<CampaignComparisonDto> rows = new ArrayList<>();
        for (Map.Entry<Long, List<CampaignMetrics>> entry : byCampaign.entrySet()) {
            Campaign c = campaignMap.get(entry.getKey());
            DashboardSummaryResponse.KpiMetrics kpis = analyticsService.computeAggregateKpis(entry.getValue());
            rows.add(new CampaignComparisonDto(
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
            ));
        }

        rows.sort(Comparator.comparing(CampaignComparisonDto::cost).reversed());
        return rows;
    }

    private GoogleAccount resolveAccount(Long userId, Long accountId) {
        if (accountId != null) {
            return googleAccountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Google Ads account not found."));
        }
        List<GoogleAccount> accounts = googleAccountRepository.findByUserIdOrderByConnectedAtDesc(userId);
        return accounts.stream()
            .filter(a -> !a.isDemoAccount() && GoogleAccount.STATUS_CONNECTED.equalsIgnoreCase(a.getConnectionStatus()))
            .findFirst()
            .orElse(accounts.isEmpty() ? null : accounts.get(0));
    }
}
