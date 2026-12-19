package com.ads.dashboard.dto;

import java.time.Instant;
import java.util.List;

public record IntegrationStatusResponse(
    boolean oauthConfigured,
    boolean developerTokenConfigured,
    boolean liveModeReady,
    String redirectUri
) {
    public record ConnectUrlResponse(
        String authorizationUrl,
        boolean configured
    ) {}

    public record SyncResultDto(
        Long accountId,
        String accountName,
        String syncStatus,
        int campaignsSynced,
        int metricRowsSynced,
        boolean demoData,
        Instant syncedAt,
        String message
    ) {}

    public record SyncHistoryDto(
        Long id,
        Long googleAccountId,
        String accountName,
        String customerId,
        boolean demoMode,
        Instant syncStartedAt,
        Instant syncCompletedAt,
        String syncStatus,
        String errorMessage
    ) {}

    public record PagedResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalItems,
        int totalPages
    ) {}
}
