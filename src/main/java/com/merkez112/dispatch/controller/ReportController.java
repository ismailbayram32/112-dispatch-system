package com.merkez112.dispatch.controller;

import com.merkez112.dispatch.dto.ReportSummary;
import com.merkez112.dispatch.dto.StatsResponse;
import com.merkez112.dispatch.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ReportSummary> getSummary() {
        return ResponseEntity.ok(reportService.getSummary());
    }

    @GetMapping("/stats")
    public ResponseEntity<StatsResponse> getStats() {
        return ResponseEntity.ok(reportService.getStats());
    }
}
