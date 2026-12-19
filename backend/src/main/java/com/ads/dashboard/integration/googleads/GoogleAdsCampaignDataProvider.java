package com.ads.dashboard.integration.googleads;

import com.ads.dashboard.entity.Campaign;
import com.ads.dashboard.entity.CampaignMetrics;
import com.ads.dashboard.entity.GoogleAccount;
import com.ads.dashboard.exception.GoogleAdsIntegrationException;
import com.ads.dashboard.provider.CampaignDataProvider;
import com.ads.dashboard.repository.CampaignMetricsRepository;
import com.ads.dashboard.repository.CampaignRepository;
import com.ads.dashboard.security.TokenEncryptionService;
import com.google.ads.googleads.v17.services.GoogleAdsRow;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class GoogleAdsCampaignDataProvider implements CampaignDataProvider {

    private final GoogleAdsClientService clientService;
    private final GoogleAdsMapper mapper;
    private final TokenEncryptionService encryptionService;
    private final CampaignRepository campaignRepository;
    private final CampaignMetricsRepository metricsRepository;

    public GoogleAdsCampaignDataProvider(
        GoogleAdsClientService clientService,
        GoogleAdsMapper mapper,
        TokenEncryptionService encryptionService,
        CampaignRepository campaignRepository,
        CampaignMetricsRepository metricsRepository
    ) {
        this.clientService = clientService;
        this.mapper = mapper;
        this.encryptionService = encryptionService;
        this.campaignRepository = campaignRepository;
        this.metricsRepository = metricsRepository;
    }

    @Override
    public boolean supports(GoogleAccount account) {
        return account != null && !account.isDemoAccount();
    }

    @Override
    public String getProviderMode() {
        return "LIVE";
    }

    @Override
    @Transactional
    public SyncOutcome syncAccountCampaigns(GoogleAccount account) {
        if (!StringUtils.hasText(account.getEncryptedRefreshToken())) {
            throw new GoogleAdsIntegrationException(
                "No OAuth refresh token found for Google Ads account " + account.getCustomerId() + ". Please reconnect via Google OAuth.",
                HttpStatus.UNAUTHORIZED,
                "MISSING_OAUTH_TOKEN"
            );
        }

        String refreshToken = encryptionService.decrypt(account.getEncryptedRefreshToken());
        List<GoogleAdsRow> rows = clientService.fetchCampaignPerformanceRows(account.getCustomerId(), refreshToken);

        Set<Long> syncedCampaignIds = new HashSet<>();
        int metricRowsSynced = 0;

        for (GoogleAdsRow row : rows) {
            String googleCampaignId = String.valueOf(row.getCampaign().getId());
            Campaign existingCampaign = campaignRepository
                .findByGoogleAccountIdAndGoogleCampaignId(account.getId(), googleCampaignId)
                .orElse(null);

            Campaign savedCampaign = campaignRepository.save(mapper.mapCampaign(row, account, existingCampaign));
            syncedCampaignIds.add(savedCampaign.getId());

            LocalDate reportDate = LocalDate.parse(row.getSegments().getDate());
            CampaignMetrics existingMetrics = metricsRepository
                .findByCampaignIdAndReportDate(savedCampaign.getId(), reportDate)
                .orElse(null);

            metricsRepository.save(mapper.mapMetrics(row, savedCampaign, existingMetrics));
            metricRowsSynced++;
        }

        return new SyncOutcome(syncedCampaignIds.size(), metricRowsSynced);
    }
}
