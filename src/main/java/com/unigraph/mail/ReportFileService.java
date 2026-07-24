package com.unigraph.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class ReportFileService {

    @Value("${report.output.directory}")
    private String outputDirectory;

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmm");

    public String saveCsv(String csvContent, String periodLabel) {
        try {
            Path dir = Path.of(outputDirectory);
            Files.createDirectories(dir);
            String fileName = periodLabel.toLowerCase() + "-report_" + LocalDateTime.now().format(TS) + ".csv";
            Path file = dir.resolve(fileName);
            Files.writeString(file, csvContent, StandardCharsets.UTF_8);
            log.info("Saved generated report to {}", file.toAbsolutePath());
            return fileName;
        } catch (IOException e) {
            log.error("Failed to save report file: {}", e.getMessage(), e);
            return periodLabel.toLowerCase() + "-report.csv";
        }
    }

    public String savePdf(byte[] pdfBytes, String periodLabel) {
        try {
            Path dir = Path.of(outputDirectory);
            Files.createDirectories(dir);
            String fileName = periodLabel.toLowerCase() + "-report_" + LocalDateTime.now().format(TS) + ".pdf";
            Path file = dir.resolve(fileName);
            Files.write(file, pdfBytes);
            log.info("Saved generated PDF report to {}", file.toAbsolutePath());
            return fileName;
        } catch (IOException e) {
            log.error("Failed to save PDF report file: {}", e.getMessage(), e);
            return periodLabel.toLowerCase() + "-report.pdf";
        }
    }
}