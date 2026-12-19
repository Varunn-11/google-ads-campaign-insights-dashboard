package com.ads.dashboard.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class GoogleAdsConfig {

    @Value("${google.ads.client-id:}")
    private String clientId;

    @Value("${google.ads.client-secret:}")
    private String clientSecret;

    @Value("${google.ads.developer-token:}")
    private String developerToken;

    @Value("${google.ads.login-customer-id:}")
    private String loginCustomerId;

    @Value("${google.ads.redirect-uri:http://localhost:8080/api/google-ads/callback}")
    private String redirectUri;

    @Value("${app.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    public boolean isOAuthConfigured() {
        return StringUtils.hasText(clientId)
            && StringUtils.hasText(clientSecret)
            && StringUtils.hasText(redirectUri);
    }

    public boolean isDeveloperTokenConfigured() {
        return StringUtils.hasText(developerToken);
    }

    public boolean isFullyConfigured() {
        return isOAuthConfigured() && isDeveloperTokenConfigured();
    }

    public String getClientId() {
        return clientId;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getDeveloperToken() {
        return developerToken;
    }

    public String getLoginCustomerId() {
        return loginCustomerId;
    }

    public String getRedirectUri() {
        return redirectUri;
    }

    public String getFrontendUrl() {
        return frontendUrl;
    }
}
