package com.ads.dashboard.service;

import com.ads.dashboard.config.GoogleAdsConfig;
import com.ads.dashboard.dto.GoogleAccountDto;
import com.ads.dashboard.dto.IntegrationStatusResponse;
import com.ads.dashboard.entity.GoogleAccount;
import com.ads.dashboard.entity.SyncHistory;
import com.ads.dashboard.entity.User;
import com.ads.dashboard.exception.BadRequestException;
import com.ads.dashboard.exception.GoogleAdsIntegrationException;
import com.ads.dashboard.exception.ResourceNotFoundException;
import com.ads.dashboard.integration.googleads.GoogleAdsClientService;
import com.ads.dashboard.repository.CampaignRepository;
import com.ads.dashboard.repository.GoogleAccountRepository;
import com.ads.dashboard.repository.SyncHistoryRepository;
import com.ads.dashboard.repository.UserRepository;
import com.ads.dashboard.security.OAuthStateService;
import com.ads.dashboard.security.TokenEncryptionService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
public class GoogleAdsService {

    private final GoogleAccountRepository googleAccountRepository;
    private final CampaignRepository campaignRepository;
    private final SyncHistoryRepository syncHistoryRepository;
    private final UserRepository userRepository;
    private final GoogleAdsClientService clientService;
    private final TokenEncryptionService encryptionService;
    private final OAuthStateService oauthStateService;
    private final GoogleAdsConfig googleAdsConfig;
    private final AuthService authService;
    private final SyncService syncService;

    public GoogleAdsService(
        GoogleAccountRepository googleAccountRepository,
        CampaignRepository campaignRepository,
        SyncHistoryRepository syncHistoryRepository,
        UserRepository userRepository,
        GoogleAdsClientService clientService,
        TokenEncryptionService encryptionService,
        OAuthStateService oauthStateService,
        GoogleAdsConfig googleAdsConfig,
        AuthService authService,
        SyncService syncService
    ) {
        this.googleAccountRepository = googleAccountRepository;
        this.campaignRepository = campaignRepository;
        this.syncHistoryRepository = syncHistoryRepository;
        this.userRepository = userRepository;
        this.clientService = clientService;
        this.encryptionService = encryptionService;
        this.oauthStateService = oauthStateService;
        this.googleAdsConfig = googleAdsConfig;
        this.authService = authService;
        this.syncService = syncService;
    }

    public IntegrationStatusResponse getIntegrationStatus() {
        return new IntegrationStatusResponse(
            googleAdsConfig.isOAuthConfigured(),
            googleAdsConfig.isDeveloperTokenConfigured(),
            googleAdsConfig.isFullyConfigured(),
            googleAdsConfig.getRedirectUri()
        );
    }

    public IntegrationStatusResponse.ConnectUrlResponse initiateOAuthConnection(Long userId, String customerId) {
        if (!StringUtils.hasText(customerId)) {
            throw new BadRequestException("Google Ads Customer ID is required (e.g. 123-456-7890).");
        }
        String normalizedCustomerId = customerId.trim();
        if (normalizedCustomerId.startsWith("DEMO-")) {
            throw new BadRequestException("Use the Demo Mode toggle for demo accounts.");
        }

        String state = oauthStateService.createState(userId, normalizedCustomerId);
        String authUrl = clientService.buildAuthorizationUrl(state);
        return new IntegrationStatusResponse.ConnectUrlResponse(authUrl, googleAdsConfig.isFullyConfigured());
    }

    @Transactional
    public String handleOAuthCallback(String code, String state, String error) {
        String frontendBase = googleAdsConfig.getFrontendUrl();
        if (StringUtils.hasText(error)) {
            return frontendBase + "/google-ads-accounts?oauthError=" + error;
        }

        OAuthStateService.StateEntry stateEntry = oauthStateService.consumeState(state)
            .orElseThrow(() -> new GoogleAdsIntegrationException(
                "Invalid or expired OAuth state parameter.",
                HttpStatus.BAD_REQUEST,
                "INVALID_OAUTH_STATE"
            ));

        String refreshToken = clientService.exchangeCodeForRefreshToken(code);
        String encryptedToken = encryptionService.encrypt(refreshToken);

        User user = userRepository.findById(stateEntry.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        GoogleAccount account = googleAccountRepository
            .findByUserIdAndCustomerId(user.getId(), stateEntry.customerId())
            .orElseGet(GoogleAccount::new);

        account.setUser(user);
        account.setCustomerId(stateEntry.customerId());
        account.setAccountName("Google Ads Account " + stateEntry.customerId());
        account.setEncryptedRefreshToken(encryptedToken);
        account.setConnectionStatus(GoogleAccount.STATUS_CONNECTED);
        account.setConnectedAt(Instant.now());
        account = googleAccountRepository.save(account);

        try {
            syncService.synchronizeAccount(user.getId(), account.getId());
        } catch (Exception ignored) {
            // Sync failure details are already recorded in sync_history
        }

        return frontendBase + "/google-ads-accounts?connected=true";
    }

    @Transactional(readOnly = true)
    public List<GoogleAccountDto> listUserAccounts(Long userId) {
        return googleAccountRepository.findByUserIdOrderByConnectedAtDesc(userId)
            .stream()
            .map(acc -> {
                Instant lastSync = syncHistoryRepository
                    .findFirstByGoogleAccountIdAndSyncStatusOrderBySyncCompletedAtDesc(
                        acc.getId(), SyncHistory.STATUS_SUCCESS
                    )
                    .map(SyncHistory::getSyncCompletedAt)
                    .orElse(null);

                long campaignCount = campaignRepository.findFilteredCampaigns(userId, acc.getId(), null, null).size();

                return new GoogleAccountDto(
                    acc.getId(),
                    acc.getCustomerId(),
                    acc.getAccountName(),
                    acc.getConnectionStatus(),
                    acc.isDemoAccount(),
                    acc.getConnectedAt(),
                    lastSync,
                    campaignCount
                );
            })
            .toList();
    }

    @Transactional
    public GoogleAccountDto enableDemoAccount(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        GoogleAccount demo = authService.provisionDemoAccountForUser(user);
        long campaignCount = campaignRepository.findFilteredCampaigns(userId, demo.getId(), null, null).size();
        Instant lastSync = syncHistoryRepository
            .findFirstByGoogleAccountIdAndSyncStatusOrderBySyncCompletedAtDesc(demo.getId(), SyncHistory.STATUS_SUCCESS)
            .map(SyncHistory::getSyncCompletedAt)
            .orElse(null);

        return new GoogleAccountDto(
            demo.getId(),
            demo.getCustomerId(),
            demo.getAccountName(),
            demo.getConnectionStatus(),
            true,
            demo.getConnectedAt(),
            lastSync,
            campaignCount
        );
    }

    @Transactional
    public void disconnectAccount(Long userId, Long accountId) {
        GoogleAccount account = googleAccountRepository.findByIdAndUserId(accountId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Google Ads account not found."));
        googleAccountRepository.delete(account);
    }
}
