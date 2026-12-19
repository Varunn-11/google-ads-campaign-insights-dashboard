package com.ads.dashboard.provider;

import com.ads.dashboard.entity.Campaign;
import com.ads.dashboard.entity.CampaignMetrics;
import com.ads.dashboard.entity.GoogleAccount;
import com.ads.dashboard.repository.CampaignMetricsRepository;
import com.ads.dashboard.repository.CampaignRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Component
public class DemoCampaignDataProvider implements CampaignDataProvider {

    private static final int DEMO_DAYS = 35;

    private final CampaignRepository campaignRepository;
    private final CampaignMetricsRepository metricsRepository;

    public DemoCampaignDataProvider(
        CampaignRepository campaignRepository,
        CampaignMetricsRepository metricsRepository
    ) {
        this.campaignRepository = campaignRepository;
        this.metricsRepository = metricsRepository;
    }

    @Override
    public boolean supports(GoogleAccount account) {
        return account != null && account.isDemoAccount();
    }

    @Override
    public String getProviderMode() {
        return "DEMO";
    }

    @Override
    @Transactional
    public SyncOutcome syncAccountCampaigns(GoogleAccount account) {
        List<DemoCampaignSpec> specs = List.of(
            new DemoCampaignSpec("DEMO-CMP-1001", "Search - Brand Protection", "SEARCH", "ENABLED", new BigDecimal("85.00"), 18500, 0.088, 0.72, 0.092, 165.0),
            new DemoCampaignSpec("DEMO-CMP-1002", "Search - High Intent SaaS", "SEARCH", "ENABLED", new BigDecimal("210.00"), 14200, 0.049, 2.35, 0.068, 290.0),
            new DemoCampaignSpec("DEMO-CMP-1003", "Performance Max - Core Catalog", "PERFORMANCE_MAX", "ENABLED", new BigDecimal("320.00"), 34000, 0.032, 1.48, 0.054, 240.0),
            new DemoCampaignSpec("DEMO-CMP-1004", "Shopping - Best Sellers", "SHOPPING", "ENABLED", new BigDecimal("175.00"), 22600, 0.037, 1.15, 0.061, 195.0),
            new DemoCampaignSpec("DEMO-CMP-1005", "Display - Remarketing Funnel", "DISPLAY", "PAUSED", new BigDecimal("65.00"), 41000, 0.011, 0.64, 0.029, 130.0),
            new DemoCampaignSpec("DEMO-CMP-1006", "Video - Product Walkthrough", "VIDEO", "ENABLED", new BigDecimal("120.00"), 29500, 0.016, 0.92, 0.024, 145.0)
        );

        int campaignsSynced = 0;
        int metricRowsSynced = 0;
        LocalDate today = LocalDate.now();

        for (int idx = 0; idx < specs.size(); idx++) {
            DemoCampaignSpec spec = specs.get(idx);
            Campaign campaign = campaignRepository
                .findByGoogleAccountIdAndGoogleCampaignId(account.getId(), spec.googleCampaignId())
                .orElseGet(Campaign::new);

            campaign.setGoogleAccount(account);
            campaign.setGoogleCampaignId(spec.googleCampaignId());
            campaign.setCampaignName(spec.name());
            campaign.setCampaignType(spec.type());
            campaign.setCampaignStatus(spec.status());
            campaign.setDailyBudget(spec.dailyBudget());
            campaign = campaignRepository.save(campaign);
            campaignsSynced++;

            for (int dayOffset = DEMO_DAYS - 1; dayOffset >= 0; dayOffset--) {
                LocalDate date = today.minusDays(dayOffset);
                if (metricsRepository.findByCampaignIdAndReportDate(campaign.getId(), date).isPresent()) {
                    continue;
                }

                // Deterministic realistic curve with weekday/weekend variation and growth trend
                double weekdayFactor = (date.getDayOfWeek().getValue() >= 6) ? 0.82 : 1.08;
                double wave = 0.88 + 0.24 * Math.sin((dayOffset + idx * 3) * 0.45);
                double growth = 1.0 + ((DEMO_DAYS - dayOffset) * 0.004);
                double factor = weekdayFactor * wave * growth;

                long impressions = Math.max(250L, Math.round(spec.baseImpressions() * factor));
                double ctrRatio = spec.baseCtr() * (0.92 + 0.16 * Math.cos((dayOffset + idx) * 0.5));
                long clicks = Math.max(10L, Math.round(impressions * ctrRatio));

                double cpcValue = spec.baseCpc() * (0.93 + 0.14 * Math.sin((dayOffset * 0.7) + idx));
                BigDecimal cost = BigDecimal.valueOf(clicks * cpcValue).setScale(2, RoundingMode.HALF_UP);

                double cvrRatio = spec.baseCvr() * (0.90 + 0.20 * Math.cos((dayOffset * 0.35) + idx));
                BigDecimal conversions = BigDecimal.valueOf(clicks * cvrRatio).setScale(2, RoundingMode.HALF_UP);

                BigDecimal conversionValue = conversions
                    .multiply(BigDecimal.valueOf(spec.avgOrderValue()))
                    .setScale(2, RoundingMode.HALF_UP);

                CampaignMetrics metric = new CampaignMetrics();
                metric.setCampaign(campaign);
                metric.setReportDate(date);
                metric.setImpressions(impressions);
                metric.setClicks(clicks);
                metric.setCost(cost);
                metric.setConversions(conversions);
                metric.setConversionValue(conversionValue);
                metricsRepository.save(metric);
                metricRowsSynced++;
            }
        }

        return new SyncOutcome(campaignsSynced, metricRowsSynced);
    }

    private record DemoCampaignSpec(
        String googleCampaignId,
        String name,
        String type,
        String status,
        BigDecimal dailyBudget,
        long baseImpressions,
        double baseCtr,
        double baseCpc,
        double baseCvr,
        double avgOrderValue
    ) {}
}
