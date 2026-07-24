package com.unigraph.controller;

import com.unigraph.scheduler.DepartmentReportScheduler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportTriggerController {

    private final DepartmentReportScheduler scheduler;

    public ReportTriggerController(DepartmentReportScheduler scheduler) {
        this.scheduler = scheduler;
    }

    @PostMapping("/trigger")
    public ResponseEntity<String> trigger(@RequestParam String type) {
        switch (type.toLowerCase()) {
            case "weekly" -> {
                scheduler.runSummaryOnly("Weekly");
                return ResponseEntity.ok("Weekly report triggered.");
            }
            case "monthly" -> {
                scheduler.runSummaryOnly("Monthly");
                scheduler.runPerDepartmentReports("Monthly");
                return ResponseEntity.ok("Monthly report triggered.");
            }
            default -> { return ResponseEntity.badRequest().body("type must be 'weekly' or 'monthly'"); }
        }
    }
}