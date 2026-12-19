package com.ads.dashboard.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PerformancePointDto(
    LocalDate date,
    long impressions,
    long clicks,
    BigDecimal conversions,
    BigDecimal cost,
    BigDecimal conversionValue,
    BigDecimal ctr,
    BigDecimal cpc,
    BigDecimal conversionRate
) {}
