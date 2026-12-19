package com.ads.dashboard.provider;

import com.ads.dashboard.entity.GoogleAccount;

public interface CampaignDataProvider {

    boolean supports(GoogleAccount account);

    SyncOutcome syncAccountCampaigns(GoogleAccount account);

    String getProviderMode();

    record SyncOutcome(int campaignsSynced, int metricRowsSynced) {}
}
