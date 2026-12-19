package com.ads.dashboard.service;

import com.ads.dashboard.dto.IntegrationStatusResponse;
import com.ads.dashboard.entity.GoogleAccount;
import com.ads.dashboard.entity.SyncHistory;
import com.ads.dashboard.exception.GoogleAdsIntegrationException;
import com.ads.dashboard.exception.ResourceNotFoundException;
import com.ads.dashboard.provider.CampaignDataProvider;
import com.ads.dashboard.repository.GoogleAccountRepository;
import com.ads.dashboard.repository.SyncHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class SyncService {

    private final GoogleAccountRepository googleAccountRepository;
    private final SyncHistoryRepository syncHistoryRepository;
    private final List<CampaignDataProvider> providers;

    public SyncService(
        GoogleAccountRepository googleAccountRepository,
        SyncHistoryRepository syncHistoryRepository,
        List<CampaignDataProvider> providers
    ) {
        this.googleAccountRepository = googleAccountRepository;
        this.syncHistoryRepository = syncHistoryRepository;
        this.providers = providers;
    }

    @Transactional(noRollbackFor = GoogleAdsIntegrationException.class)
    public IntegrationStatusResponse.SyncResultDto synchronizeAccount(Long userId, Long accountId) {
        GoogleAccount account = googleAccountRepository.findByIdAndUserId(accountId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Google Ads account not found."));

        CampaignDataProvider provider = providers.stream()
            .filter(p -> p.supports(account))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No CampaignDataProvider registered for account type."));

        SyncHistory history = new SyncHistory();
        history.setGoogleAccount(account);
        history.setSyncStartedAt(Instant.now());
        history.setSyncStatus(SyncHistory.STATUS_IN_PROGRESS);
        history = syncHistoryRepository.save(history);

        try {
            CampaignDataProvider.SyncOutcome outcome = provider.syncAccountCampaigns(account);
            Instant completedAt = Instant.now();

            if (!account.isDemoAccount()) {
                account.setConnectionStatus(GoogleAccount.STATUS_CONNECTED);
                googleAccountRepository.save(account);
            }

            history.setSyncCompletedAt(completedAt);
            history.setSyncStatus(SyncHistory.STATUS_SUCCESS);
            history.setErrorMessage(
                (account.isDemoAccount() ? "DEMO DATA sync complete: " : "Google Ads API sync complete: ")
                + outcome.campaignsSynced() + " campaigns, " + outcome.metricRowsSynced() + " daily rows processed."
            );
            syncHistoryRepository.save(history);

            return new IntegrationStatusResponse.SyncResultDto(
                account.getId(),
                account.getAccountName(),
                SyncHistory.STATUS_SUCCESS,
                outcome.campaignsSynced(),
                outcome.metricRowsSynced(),
                account.isDemoAccount(),
                completedAt,
                history.getErrorMessage()
            );
        } catch (Exception ex) {
            history.setSyncCompletedAt(Instant.now());
            history.setSyncStatus(SyncHistory.STATUS_FAILED);
            history.setErrorMessage(ex.getMessage());
            syncHistoryRepository.save(history);

            if (!account.isDemoAccount()) {
                account.setConnectionStatus(GoogleAccount.STATUS_ERROR);
                googleAccountRepository.save(account);
            }
            if (ex instanceof GoogleAdsIntegrationException gae) {
                throw gae;
            }
            throw new IllegalStateException("Synchronization failed: " + ex.getMessage(), ex);
        }
    }

    @Transactional(readOnly = true)
    public List<IntegrationStatusResponse.SyncHistoryDto> getSyncHistory(Long userId, Long accountId) {
        return syncHistoryRepository.findRecentByUserId(userId, accountId)
            .stream()
            .limit(50)
            .map(sh -> new IntegrationStatusResponse.SyncHistoryDto(
                sh.getId(),
                sh.getGoogleAccount().getId(),
                sh.getGoogleAccount().getAccountName(),
                sh.getGoogleAccount().getCustomerId(),
                sh.getGoogleAccount().isDemoAccount(),
                sh.getSyncStartedAt(),
                sh.getSyncCompletedAt(),
                sh.getSyncStatus(),
                sh.getErrorMessage()
            ))
            .toList();
    }
}
