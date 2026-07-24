package com.unigraph.service.serviceimplementation;

import com.unigraph.dto.*;
import com.unigraph.mail.ReportMailService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudentBatchEnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(StudentBatchEnrollmentService.class);
    private static final int CHUNK_SIZE = 50;
    private final BatchChunkProcessor chunkProcessor;

    public StudentBatchEnrollmentService(BatchChunkProcessor chunkProcessor,
                                         ReportMailService reportMailService) {
        this.chunkProcessor = chunkProcessor;
    }

    public BatchEnrollmentSummary processCsv(MultipartFile file) {
        List<CsvStudentRow> allRows = parseCsv(file);
        List<BatchEnrollmentRowResult> allResults = new ArrayList<>();
        int successCount = 0;

        int totalChunks = (int) Math.ceil(allRows.size() / (double) CHUNK_SIZE);
        for (int i = 0; i < allRows.size(); i += CHUNK_SIZE) {
            List<CsvStudentRow> chunk = allRows.subList(i, Math.min(i + CHUNK_SIZE, allRows.size()));
            int chunkNumber = (i / CHUNK_SIZE) + 1;
            log.info("Processing chunk {}/{} ({} rows)...", chunkNumber, totalChunks, chunk.size());
            // This call crosses into a different Spring bean, so @Transactional
            // on processChunk actually takes effect — each chunk commits (or
            // rolls back) as one unit.
            List<ChunkRowOutcome> outcomes = chunkProcessor.processChunk(chunk);
            for (ChunkRowOutcome outcome : outcomes) {
                allResults.add(new BatchEnrollmentRowResult(
                        outcome.getRowNumber(), outcome.getEmail(), outcome.isSuccess(), outcome.getMessage()));
                if (outcome.isSuccess()) {
                    successCount++;
                }
            }
            log.info("Chunk {}/{} done: {}/{} succeeded", chunkNumber, totalChunks,
                    outcomes.stream().filter(ChunkRowOutcome::isSuccess).count(), chunk.size());
        }
        return new BatchEnrollmentSummary(allRows.size(), successCount, allRows.size() - successCount, allResults);
    }

    private List<CsvStudentRow> parseCsv(MultipartFile file) {
        List<CsvStudentRow> rows = new ArrayList<>();
        try (var reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setHeader().setSkipHeaderRecord(true).setTrim(true)
                     .setIgnoreHeaderCase(true)
                     .build()
                     .parse(reader)) {

            int rowNumber = 0;
            for (CSVRecord record : parser) {
                rowNumber++;
                rows.add(new CsvStudentRow(
                        rowNumber,
                        getOrBlank(record, "name"),
                        getOrBlank(record, "email"),
                        getOrBlank(record, "city"),
                        getOrBlank(record, "mobileNumber"),
                        getOrBlank(record, "courseName"),
                        getOrBlank(record, "departmentName")
                ));
            }
        } catch (IOException e) {
            log.error("Failed to parse uploaded CSV: {}", e.getMessage(), e);
            throw new RuntimeException("Could not read CSV file: " + e.getMessage(), e);
        }
        return rows;
    }

    private String getOrBlank(CSVRecord record, String column) {
        return record.isMapped(column) ? record.get(column) : "";
    }
}