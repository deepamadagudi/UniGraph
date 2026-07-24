package com.unigraph.mail;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.ByteArrayOutputStream;

import com.unigraph.model.report.DepartmentReportSummary;
import com.unigraph.model.report.DepartmentReport;

@Slf4j
@Component
public class ReportPdfService {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(31, 78, 120));
    private static final Font SECTION_FONT = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(31, 78, 120));
    private static final Font HEADER_FONT = new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE);
    private static final Font CELL_FONT = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
    private static final Font META_FONT = new Font(Font.HELVETICA, 10, Font.ITALIC, Color.DARK_GRAY);

    /** Builds a PDF for the full all-departments summary. Returns raw PDF bytes. */
    public byte[] buildSummaryPdf(DepartmentReportSummary summary, String periodLabel) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("UniGraph Academic Report — " + periodLabel, TITLE_FONT));
            document.add(new Paragraph(
                    "Totals: " + summary.getTotalDepartments() + " departments, "
                            + summary.getTotalCourses() + " courses, "
                            + summary.getTotalEnrollments() + " enrollments.",
                    META_FONT));
            document.add(Chunk.NEWLINE);

            for (var dept : summary.getDepartments()) {
                addDepartmentSection(document, dept);
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to build summary PDF: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    /** Builds a PDF for a single department report. */
    public byte[] buildDepartmentPdf(DepartmentReport dept, String periodLabel) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph(dept.getDepartmentName() + " — " + periodLabel + " Report", TITLE_FONT));
            document.add(Chunk.NEWLINE);
            addDepartmentSection(document, dept);

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to build department PDF: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    private void addDepartmentSection(Document document, DepartmentReport dept) throws DocumentException {
        document.add(new Paragraph(dept.getDepartmentName() + " (Head: " + dept.getHead() + ")", SECTION_FONT));
        document.add(new Paragraph(
                dept.getTotalCourses() + " courses, " + dept.getTotalEnrollments() + " enrollments",
                META_FONT));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3f, 1f, 1f, 1f, 1f});

        for (String h : new String[]{"Course", "Credits", "Capacity", "Enrolled", "Available"}) {
            var cell = new com.lowagie.text.pdf.PdfPCell(new Phrase(h, HEADER_FONT));
            cell.setBackgroundColor(new Color(31, 78, 120));
            cell.setPadding(5);
            table.addCell(cell);
        }

        for (var course : dept.getCourses()) {
            table.addCell(new Phrase(course.getCourseName(), CELL_FONT));
            table.addCell(new Phrase(String.valueOf(course.getCredits()), CELL_FONT));
            table.addCell(new Phrase(String.valueOf(course.getCapacity()), CELL_FONT));
            table.addCell(new Phrase(String.valueOf(course.getEnrolledCount()), CELL_FONT));
            table.addCell(new Phrase(String.valueOf(course.getAvailableSeats()), CELL_FONT));
        }

        document.add(table);
        document.add(Chunk.NEWLINE);
    }
}