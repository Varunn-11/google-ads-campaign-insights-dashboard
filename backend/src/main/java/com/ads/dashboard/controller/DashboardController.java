package com.ads.dashboard.controller;

import com.ads.dashboard.dto.CampaignComparisonDto;
import com.ads.dashboard.dto.DashboardSummaryResponse;
import com.ads.dashboard.dto.PerformancePointDto;
import com.ads.dashboard.security.UserPrincipal;
import com.ads.dashboard.service.DashboardService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) Long campaignId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(dashboardService.getSummary(
            principal.getId(), accountId, campaignId, startDate, endDate
        ));
    }

    @GetMapping("/performance")
    public ResponseEntity<List<PerformancePointDto>> getPerformance(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) Long campaignId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(dashboardService.getPerformanceSeries(
            principal.getId(), accountId, campaignId, startDate, endDate
        ));
    }

    @GetMapping("/comparison")
    public ResponseEntity<List<CampaignComparisonDto>> getComparison(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(dashboardService.getCampaignComparison(
            principal.getId(), accountId, startDate, endDate
        ));
    }
}
