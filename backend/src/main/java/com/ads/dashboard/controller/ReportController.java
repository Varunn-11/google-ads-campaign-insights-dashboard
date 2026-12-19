package com.ads.dashboard.controller;

import com.ads.dashboard.dto.CampaignComparisonDto;
import com.ads.dashboard.dto.ReportSummaryResponse;
import com.ads.dashboard.security.UserPrincipal;
import com.ads.dashboard.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ReportSummaryResponse> getSummaryReport(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(reportService.getReportSummary(
            principal.getId(), accountId, startDate, endDate
        ));
    }

    @GetMapping("/campaigns")
    public ResponseEntity<List<CampaignComparisonDto>> getCampaignsReport(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(reportService.getCampaignReport(
            principal.getId(), accountId, startDate, endDate
        ));
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportCsv(
        @AuthenticationPrincipal UserPrincipal principal,
        @RequestParam(required = false) Long accountId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        String csv = reportService.exportCsv(principal.getId(), accountId, startDate, endDate);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"google-ads-campaign-report.csv\"")
            .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
            .body(csv);
    }
}
