package com.unigraph.scheduler;

import com.unigraph.mail.*;
import com.unigraph.service.service.DepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import com.unigraph.model.report.DepartmentReportSummary;
import com.unigraph.model.report.DepartmentReport;
import com.unigraph.mail.ReportPdfService;

@Slf4j
@Component
public class DepartmentReportScheduler {

    private final DepartmentService departmentService;
    private final ReportContentBuilder contentBuilder;
    private final ReportPdfService pdfService;
    private final ReportMailService mailService;
    private final ReportFileService fileService;
    private final ReportMailProperties mailProperties;

    @Value("${report.schedule.weekly-enabled}")
    private boolean weeklyEnabled;

    @Value("${report.schedule.monthly-enabled}")
    private boolean monthlyEnabled;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public DepartmentReportScheduler(DepartmentService departmentService,
                                     ReportContentBuilder contentBuilder,
                                     ReportPdfService pdfService,
                                     ReportMailService mailService,
                                     ReportFileService fileService,
                                     ReportMailProperties mailProperties) {
        this.departmentService = departmentService;
        this.contentBuilder = contentBuilder;
        this.pdfService = pdfService;
        this.mailService = mailService;
        this.fileService = fileService;
        this.mailProperties = mailProperties;
    }

    @Scheduled(cron = "${report.schedule.weekly-cron}")
    public void runWeeklyReport() {
        if (!weeklyEnabled) { log.info("Weekly job disabled — skipping."); return; }
        runSummaryOnly("Weekly");
    }// no direct html  in the mail

    @Scheduled(cron = "${report.schedule.monthly-cron}")
    public void runMonthlyReport() {
        if (!monthlyEnabled) { log.info("Monthly job disabled — skipping."); return; }
        runSummaryOnly("Monthly");
        runPerDepartmentReports("Monthly");
    }
    public void runSummaryOnly(String periodLabel) {
        DepartmentReportSummary summary = departmentService.getAllDepartmentReports();
        String label = periodLabel + " (" + LocalDate.now().format(DATE_FMT) + ")";
        String html = contentBuilder.buildSummaryHtml(summary, label);
        String csv = contentBuilder.buildCsv(summary);
        byte[] pdf = pdfService.buildSummaryPdf(summary, label);
        String csvFileName = fileService.saveCsv(csv, periodLabel);
        String pdfFileName = fileService.savePdf(pdf, periodLabel);
        var attachments = java.util.List.of(
                new ReportMailService.Attachment(csvFileName, csv.getBytes(java.nio.charset.StandardCharsets.UTF_8), "text/csv"),
                new ReportMailService.Attachment(pdfFileName, pdf, "application/pdf")
        );
        mailService.sendReportEmail(mailProperties.managementRecipientsCsv(),
                "Academic Report Summary — " + label, html, attachments);
        log.info("{} summary sent to management (CSV + PDF).", periodLabel);
    }

    public void runPerDepartmentReports(String periodLabel) {
        if (mailProperties.getDepartmentRecipients() == null || mailProperties.getDepartmentRecipients().isEmpty()) {
            log.info("No per-department recipients configured — skipping.");
            return;
        }
        String label = periodLabel + " (" + LocalDate.now().format(DATE_FMT) + ")";
        mailProperties.getDepartmentRecipients().forEach((deptId, recipientEmail) -> {
            try {
                DepartmentReport dept = departmentService.getDepartmentReportById(deptId);
                if (dept == null) { log.warn("Department id {} not found.", deptId); return; }
                String html = contentBuilder.buildDepartmentHtml(dept, label);
                byte[] pdf = pdfService.buildDepartmentPdf(dept, label);
                String pdfFileName = dept.getDepartmentName().toLowerCase().replace(" ", "-") + "-report.pdf";
                var attachments = java.util.List.of(
                        new ReportMailService.Attachment(pdfFileName, pdf, "application/pdf")
                );
                mailService.sendReportEmail(recipientEmail, dept.getDepartmentName() + " Report — " + label, html, attachments);
            } catch (Exception e) {
                log.error("Failed for department id {}: {}", deptId, e.getMessage(), e);
            }
        });
    }

//    public void runSummaryOnly(String periodLabel) {
//        DepartmentReportSummary summary = departmentService.getAllDepartmentReports();
//        String label = periodLabel + " (" + LocalDate.now().format(DATE_FMT) + ")";
//        String html = contentBuilder.buildSummaryHtml(summary, label);
//        String csv = contentBuilder.buildCsv(summary);
//        String fileName = fileService.saveCsv(csv, periodLabel);
//        mailService.sendReportEmail(mailProperties.managementRecipientsCsv(),
//                "Academic Report Summary — " + label, html, csv, fileName);
//        log.info("{} summary sent to management.", periodLabel);
//    }
//
//    public void runPerDepartmentReports(String periodLabel) {
//        if (mailProperties.getDepartmentRecipients() == null || mailProperties.getDepartmentRecipients().isEmpty()) {
//            log.info("No per-department recipients configured — skipping.");
//            return;
//        }
//        String label = periodLabel + " (" + LocalDate.now().format(DATE_FMT) + ")";
//        mailProperties.getDepartmentRecipients().forEach((deptId, recipientEmail) -> {
//            try {
//                DepartmentReport dept = departmentService.getDepartmentReportById(deptId);
//                if (dept == null) { log.warn("Department id {} not found.", deptId); return; }
//                String html = contentBuilder.buildDepartmentHtml(dept, label);
//                mailService.sendReportEmail(recipientEmail, dept.getDepartmentName() + " Report — " + label, html, null, null);
//            } catch (Exception e) {
//                log.error("Failed for department id {}: {}", deptId, e.getMessage(), e);
//            }
//        });
//    }
}