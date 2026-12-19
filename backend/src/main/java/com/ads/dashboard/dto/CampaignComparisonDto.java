package com.ads.dashboard.dto;

import java.math.BigDecimal;

public record CampaignComparisonDto(
    Long campaignId,
    String googleCampaignId,
    String campaignName,
    String campaignType,
    String campaignStatus,
    BigDecimal dailyBudget,
    long impressions,
    long clicks,
    BigDecimal conversions,
    BigDecimal cost,
    BigDecimal conversionValue,
    BigDecimal ctr,
    BigDecimal cpc,
    BigDecimal conversionRate,
    BigDecimal costPerConversion,
    BigDecimal roas,
    boolean roasAvailable,
    boolean demoData
) {}
