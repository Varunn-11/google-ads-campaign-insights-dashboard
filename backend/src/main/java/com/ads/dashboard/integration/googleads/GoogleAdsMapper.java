package com.ads.dashboard.integration.googleads;

import com.ads.dashboard.entity.Campaign;
import com.ads.dashboard.entity.CampaignMetrics;
import com.ads.dashboard.entity.GoogleAccount;
import com.google.ads.googleads.v17.resources.CampaignBudget;
import com.google.ads.googleads.v17.services.GoogleAdsRow;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Component
public class GoogleAdsMapper {

    private static final BigDecimal MICROS_DIVISOR = new BigDecimal("1000000");

    public BigDecimal microsToStandardCurrency(long micros) {
        return BigDecimal.valueOf(micros)
            .divide(MICROS_DIVISOR, 2, RoundingMode.HALF_UP);
    }

    public Campaign mapCampaign(GoogleAdsRow row, GoogleAccount account, Campaign existing) {
        com.google.ads.googleads.v17.resources.Campaign apiCampaign = row.getCampaign();
        CampaignBudget budget = row.getCampaignBudget();

        Campaign campaign = existing != null ? existing : new Campaign();
        campaign.setGoogleAccount(account);
        campaign.setGoogleCampaignId(String.valueOf(apiCampaign.getId()));
        campaign.setCampaignName(apiCampaign.getName());
        campaign.setCampaignType(apiCampaign.getAdvertisingChannelType().name());
        campaign.setCampaignStatus(apiCampaign.getStatus().name());
        campaign.setDailyBudget(budget != null ? microsToStandardCurrency(budget.getAmountMicros()) : BigDecimal.ZERO);
        return campaign;
    }

    public CampaignMetrics mapMetrics(GoogleAdsRow row, Campaign campaign, CampaignMetrics existing) {
        var metrics = row.getMetrics();
        LocalDate reportDate = LocalDate.parse(row.getSegments().getDate());

        CampaignMetrics entity = existing != null ? existing : new CampaignMetrics();
        entity.setCampaign(campaign);
        entity.setReportDate(reportDate);
        entity.setImpressions(metrics.getImpressions());
        entity.setClicks(metrics.getClicks());
        entity.setConversions(BigDecimal.valueOf(metrics.getConversions()).setScale(2, RoundingMode.HALF_UP));
        entity.setCost(microsToStandardCurrency(metrics.getCostMicros()));

        double convValue = metrics.getConversionsValue();
        entity.setConversionValue(convValue > 0
            ? BigDecimal.valueOf(convValue).setScale(2, RoundingMode.HALF_UP)
            : null);
        return entity;
    }
}
