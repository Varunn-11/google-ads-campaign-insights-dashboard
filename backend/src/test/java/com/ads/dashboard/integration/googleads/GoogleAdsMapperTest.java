package com.ads.dashboard.integration.googleads;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GoogleAdsMapperTest {

    private final GoogleAdsMapper mapper = new GoogleAdsMapper();

    @Test
    void convertsMicrosToStandardCurrencyUnits() {
        assertEquals(new BigDecimal("12.35"), mapper.microsToStandardCurrency(12_345_678L));
        assertEquals(new BigDecimal("50.00"), mapper.microsToStandardCurrency(50_000_000L));
        assertEquals(new BigDecimal("0.00"), mapper.microsToStandardCurrency(0L));
    }
}
