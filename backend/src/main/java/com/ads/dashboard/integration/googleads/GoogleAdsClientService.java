package com.ads.dashboard.integration.googleads;

import com.ads.dashboard.config.GoogleAdsConfig;
import com.ads.dashboard.exception.GoogleAdsIntegrationException;
import com.google.ads.googleads.lib.GoogleAdsClient;
import com.google.ads.googleads.v17.errors.GoogleAdsError;
import com.google.ads.googleads.v17.errors.GoogleAdsException;
import com.google.ads.googleads.v17.services.GoogleAdsRow;
import com.google.ads.googleads.v17.services.GoogleAdsServiceClient;
import com.google.ads.googleads.v17.services.SearchGoogleAdsStreamRequest;
import com.google.ads.googleads.v17.services.SearchGoogleAdsStreamResponse;
import com.google.api.gax.rpc.ServerStream;
import com.google.auth.oauth2.UserAuthorizer;
import com.google.auth.oauth2.UserCredentials;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class GoogleAdsClientService {

    private static final String GOOGLE_ADS_SCOPE = "https://www.googleapis.com/auth/adwords";
    private static final String AUTH_BASE_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_SERVER_URI = "https://oauth2.googleapis.com/token";

    private final GoogleAdsConfig config;

    public GoogleAdsClientService(GoogleAdsConfig config) {
        this.config = config;
    }

    public String buildAuthorizationUrl(String state) {
        if (!config.isOAuthConfigured()) {
            throw new GoogleAdsIntegrationException(
                "Google Ads OAuth 2.0 credentials are not configured. Set GOOGLE_ADS_CLIENT_ID and GOOGLE_ADS_CLIENT_SECRET in environment variables.",
                HttpStatus.BAD_REQUEST,
                "OAUTH_NOT_CONFIGURED"
            );
        }

        return AUTH_BASE_URL
            + "?client_id=" + encode(config.getClientId())
            + "&redirect_uri=" + encode(config.getRedirectUri())
            + "&response_type=code"
            + "&scope=" + encode(GOOGLE_ADS_SCOPE)
            + "&access_type=offline"
            + "&prompt=consent"
            + "&state=" + encode(state);
    }

    public String exchangeCodeForRefreshToken(String authorizationCode) {
        if (!config.isOAuthConfigured()) {
            throw new GoogleAdsIntegrationException(
                "Google Ads OAuth credentials are missing.",
                HttpStatus.BAD_REQUEST,
                "OAUTH_NOT_CONFIGURED"
            );
        }

        try {
            UserAuthorizer authorizer = UserAuthorizer.newBuilder()
                .setClientId(com.google.auth.oauth2.ClientId.of(config.getClientId(), config.getClientSecret()))
                .setScopes(List.of(GOOGLE_ADS_SCOPE))
                .setTokenServerUri(URI.create(TOKEN_SERVER_URI))
                .build();

            UserCredentials credentials = authorizer.getAndStoreCredentialsFromCode(
                "oauth-exchange",
                authorizationCode,
                URI.create(config.getRedirectUri())
            );

            String refreshToken = credentials.getRefreshToken();
            if (!StringUtils.hasText(refreshToken)) {
                throw new GoogleAdsIntegrationException(
                    "Google did not return a refresh token. Revoke prior consent in Google Account permissions and reconnect with prompt=consent.",
                    HttpStatus.BAD_REQUEST,
                    "MISSING_REFRESH_TOKEN"
                );
            }
            return refreshToken;
        } catch (GoogleAdsIntegrationException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new GoogleAdsIntegrationException(
                "Failed to exchange Google OAuth authorization code: " + ex.getMessage(),
                ex,
                HttpStatus.BAD_GATEWAY,
                "OAUTH_EXCHANGE_FAILED"
            );
        }
    }

    public List<GoogleAdsRow> fetchCampaignPerformanceRows(String rawCustomerId, String refreshToken) {
        if (!config.isFullyConfigured()) {
            throw new GoogleAdsIntegrationException(
                "Google Ads API integration requires GOOGLE_ADS_CLIENT_ID, GOOGLE_ADS_CLIENT_SECRET, and GOOGLE_ADS_DEVELOPER_TOKEN.",
                HttpStatus.BAD_REQUEST,
                "GOOGLE_ADS_NOT_CONFIGURED"
            );
        }

        long customerId = parseCustomerId(rawCustomerId);
        GoogleAdsClient client = buildClient(refreshToken);

        String gaqlQuery = """
            SELECT
              campaign.id,
              campaign.name,
              campaign.advertising_channel_type,
              campaign.status,
              campaign_budget.amount_micros,
              segments.date,
              metrics.impressions,
              metrics.clicks,
              metrics.conversions,
              metrics.cost_micros,
              metrics.conversions_value
            FROM campaign
            WHERE segments.date DURING LAST_30_DAYS
              AND campaign.status != 'REMOVED'
            ORDER BY segments.date ASC
            """;

        List<GoogleAdsRow> rows = new ArrayList<>();
        try (GoogleAdsServiceClient serviceClient = client.getLatestVersion().createGoogleAdsServiceClient()) {
            SearchGoogleAdsStreamRequest request = SearchGoogleAdsStreamRequest.newBuilder()
                .setCustomerId(Long.toString(customerId))
                .setQuery(gaqlQuery)
                .build();

            ServerStream<SearchGoogleAdsStreamResponse> stream = serviceClient.searchStreamCallable().call(request);
            for (SearchGoogleAdsStreamResponse response : stream) {
                rows.addAll(response.getResultsList());
            }
            return rows;
        } catch (GoogleAdsException ex) {
            throw translateGoogleAdsException(ex);
        } catch (Exception ex) {
            throw new GoogleAdsIntegrationException(
                "Unable to communicate with Google Ads API: " + ex.getMessage(),
                ex,
                HttpStatus.BAD_GATEWAY,
                "GOOGLE_ADS_NETWORK_ERROR"
            );
        }
    }

    private GoogleAdsClient buildClient(String refreshToken) {
        UserCredentials credentials = UserCredentials.newBuilder()
            .setClientId(config.getClientId())
            .setClientSecret(config.getClientSecret())
            .setRefreshToken(refreshToken)
            .build();

        GoogleAdsClient.Builder builder = GoogleAdsClient.newBuilder()
            .setCredentials(credentials)
            .setDeveloperToken(config.getDeveloperToken());

        if (StringUtils.hasText(config.getLoginCustomerId())) {
            builder.setLoginCustomerId(parseCustomerId(config.getLoginCustomerId()));
        }

        return builder.build();
    }

    private long parseCustomerId(String rawCustomerId) {
        if (!StringUtils.hasText(rawCustomerId)) {
            throw new GoogleAdsIntegrationException(
                "Google Ads Customer ID is required.",
                HttpStatus.BAD_REQUEST,
                "INVALID_CUSTOMER_ID"
            );
        }
        String digits = rawCustomerId.replace("-", "").trim();
        try {
            return Long.parseLong(digits);
        } catch (NumberFormatException ex) {
            throw new GoogleAdsIntegrationException(
                "Invalid Google Ads Customer ID format. Expected 10 digits (e.g. 123-456-7890).",
                HttpStatus.BAD_REQUEST,
                "INVALID_CUSTOMER_ID"
            );
        }
    }

    private GoogleAdsIntegrationException translateGoogleAdsException(GoogleAdsException ex) {
        StringBuilder details = new StringBuilder();
        HttpStatus status = HttpStatus.BAD_GATEWAY;
        String code = "GOOGLE_ADS_API_ERROR";

        for (GoogleAdsError error : ex.getGoogleAdsFailure().getErrorsList()) {
            if (!details.isEmpty()) {
                details.append("; ");
            }
            details.append(error.getMessage());

            if (error.getErrorCode().hasQuotaError()) {
                status = HttpStatus.TOO_MANY_REQUESTS;
                code = "GOOGLE_ADS_QUOTA_EXCEEDED";
            } else if (error.getErrorCode().hasAuthorizationError() || error.getErrorCode().hasAuthenticationError()) {
                status = HttpStatus.UNAUTHORIZED;
                code = "GOOGLE_ADS_AUTH_ERROR";
            }
        }

        return new GoogleAdsIntegrationException(
            "Google Ads API request failed (Request ID: " + ex.getRequestId() + "): " + details,
            ex,
            status,
            code
        );
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
