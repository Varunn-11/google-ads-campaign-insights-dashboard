package com.ads.dashboard.controller;

import com.ads.dashboard.dto.GoogleAccountDto;
import com.ads.dashboard.dto.IntegrationStatusResponse;
import com.ads.dashboard.security.UserPrincipal;
import com.ads.dashboard.service.GoogleAdsService;
import com.ads.dashboard.service.SyncService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/google-ads")
public class GoogleAdsController {

    private final GoogleAdsService googleAdsService;
    private final SyncService syncService;

    public GoogleAdsController(GoogleAdsService googleAdsService, SyncService syncService) {
        this.googleAdsService = googleAdsService;
        this.syncService = syncService;
    }

    @GetMapping("/status")
    public ResponseEntity<IntegrationStatusResponse> getStatus() {
        return ResponseEntity.ok(googleAdsService.getIntegrationStatus());
    }

    @GetMapping("/connect")
    public ResponseEntity<IntegrationStatusResponse.ConnectUrlResponse> connect(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam String customerId
    ) {
        return ResponseEntity.ok(googleAdsService.initiateOAuthConnection(principal.getId(), customerId));
    }

    @GetMapping("/callback")
    public void callback(
        @RequestParam(required = false) String code,
        @RequestParam(required = false) String state,
        @RequestParam(required = false) String error,
        HttpServletResponse response
    ) throws IOException {
        String redirectTarget = googleAdsService.handleOAuthCallback(code, state, error);
        response.sendRedirect(redirectTarget);
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<GoogleAccountDto>> listAccounts(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(googleAdsService.listUserAccounts(principal.getId()));
    }

    @PostMapping("/demo/enable")
    public ResponseEntity<GoogleAccountDto> enableDemo(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(googleAdsService.enableDemoAccount(principal.getId()));
    }

    @PostMapping("/sync")
    public ResponseEntity<IntegrationStatusResponse.SyncResultDto> syncAccount(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestBody Map<String, Long> body
    ) {
        Long accountId = body.get("accountId");
        return ResponseEntity.ok(syncService.synchronizeAccount(principal.getId(), accountId));
    }

    @GetMapping("/sync-history")
    public ResponseEntity<List<IntegrationStatusResponse.SyncHistoryDto>> syncHistory(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId
    ) {
        return ResponseEntity.ok(syncService.getSyncHistory(principal.getId(), accountId));
    }

    @DeleteMapping("/accounts/{id}")
    public ResponseEntity<Void> deleteAccount(
        @AuthenticationPrincipal UserPrincipal principal,
        @PathVariable Long id
    ) {
        googleAdsService.disconnectAccount(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }
}
