package com.ads.dashboard.controller;

import com.ads.dashboard.dto.CampaignComparisonDto;
import com.ads.dashboard.dto.CampaignDetailsResponse;
import com.ads.dashboard.dto.IntegrationStatusResponse;
import com.ads.dashboard.dto.PerformancePointDto;
import com.ads.dashboard.security.UserPrincipal;
import com.ads.dashboard.service.CampaignService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping
    public ResponseEntity<IntegrationStatusResponse.PagedResponse<CampaignComparisonDto>> listCampaigns(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String search,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
        @RequestParam(defaultValue = "cost") String sortBy,
        @RequestParam(defaultValue = "desc") String sortDir,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(campaignService.getCampaigns(
            principal.getId(), accountId, status, search, startDate, endDate, sortBy, sortDir, page, size
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignDetailsResponse> getCampaignDetails(
        @AuthenticationPrincipal UserPrincipal principal,
        @PathVariable Long id,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(campaignService.getCampaignDetails(
            principal.getId(), id, startDate, endDate
        ));
    }

    @GetMapping("/{id}/metrics")
    public ResponseEntity<List<PerformancePointDto>> getCampaignMetrics(
        @AuthenticationPrincipal UserPrincipal principal,
        @PathVariable Long id,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(campaignService.getCampaignMetrics(
            principal.getId(), id, startDate, endDate
        ));
    }
}
