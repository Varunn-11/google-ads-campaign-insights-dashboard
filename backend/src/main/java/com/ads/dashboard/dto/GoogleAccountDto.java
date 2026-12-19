package com.ads.dashboard.dto;

import java.time.Instant;

public record GoogleAccountDto(
    Long id,
    String customerId,
    String accountName,
    String connectionStatus,
    boolean demoMode,
    Instant connectedAt,
    Instant lastSyncedAt,
    long campaignCount
) {}
