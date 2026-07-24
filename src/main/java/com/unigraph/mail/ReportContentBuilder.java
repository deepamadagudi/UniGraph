package com.unigraph.mail;

import org.springframework.stereotype.Component;
import java.util.List;
import com.unigraph.model.report.DepartmentReportSummary;
import com.unigraph.model.report.DepartmentReport;
import com.unigraph.model.report.CourseEnrollmentReport;

@Component
public class ReportContentBuilder {

    public String buildSummaryHtml(DepartmentReportSummary summary, String periodLabel) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:Arial,sans-serif;color:#222;'>");
        html.append("<h2 style='color:#1F4E78;'>UniGraph Academic Report — ").append(periodLabel).append("</h2>");
        html.append("<p>Totals: <b>").append(summary.getTotalDepartments()).append("</b> departments, ")
                .append("<b>").append(summary.getTotalCourses()).append("</b> courses, ")
                .append("<b>").append(summary.getTotalEnrollments()).append("</b> enrollments.</p>");

        for (var dept : summary.getDepartments()) {
            html.append("<h3 style='color:#1F4E78;margin-top:24px;'>")
                    .append(escape(dept.getDepartmentName())).append(" (Head: ")
                    .append(escape(dept.getHead())).append(")</h3>");
            html.append("<table style='border-collapse:collapse;width:100%;' border='1' cellpadding='6'>");
            html.append("<tr style='background:#1F4E78;color:#fff;'>")
                    .append("<th>Course</th><th>Credits</th><th>Capacity</th><th>Enrolled</th><th>Available</th></tr>");
            for (var course : dept.getCourses()) {
                html.append("<tr>")
                        .append("<td>").append(escape(course.getCourseName())).append("</td>")
                        .append("<td>").append(course.getCredits()).append("</td>")
                        .append("<td>").append(course.getCapacity()).append("</td>")
                        .append("<td>").append(course.getEnrolledCount()).append("</td>")
                        .append("<td>").append(course.getAvailableSeats()).append("</td>")
                        .append("</tr>");
            }
            html.append("</table>");
        }
        html.append("<p style='color:#888;font-size:12px;margin-top:32px;'>Full student-level detail is attached as a CSV file.</p>");
        html.append("</body></html>");
        return html.toString();
    }

    public String buildDepartmentHtml(DepartmentReport dept, String periodLabel) {
        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:Arial,sans-serif;color:#222;'>");
        html.append("<h2 style='color:#1F4E78;'>").append(escape(dept.getDepartmentName()))
                .append(" — ").append(periodLabel).append(" Report</h2>");
        html.append("<p>Head: <b>").append(escape(dept.getHead())).append("</b> &middot; ")
                .append(dept.getTotalCourses()).append(" courses &middot; ")
                .append(dept.getTotalEnrollments()).append(" enrollments</p>");
        html.append("<table style='border-collapse:collapse;width:100%;' border='1' cellpadding='6'>");
        html.append("<tr style='background:#1F4E78;color:#fff;'>")
                .append("<th>Course</th><th>Credits</th><th>Capacity</th><th>Enrolled</th><th>Available</th></tr>");
        for (var course : dept.getCourses()) {
            html.append("<tr>")
                    .append("<td>").append(escape(course.getCourseName())).append("</td>")
                    .append("<td>").append(course.getCredits()).append("</td>")
                    .append("<td>").append(course.getCapacity()).append("</td>")
                    .append("<td>").append(course.getEnrolledCount()).append("</td>")
                    .append("<td>").append(course.getAvailableSeats()).append("</td>")
                    .append("</tr>");
        }
        html.append("</table></body></html>");
        return html.toString();
    }

    public String buildCsv(DepartmentReportSummary summary) {
        StringBuilder csv = new StringBuilder();
        csv.append("DepartmentId,DepartmentName,Head,CourseId,CourseName,Credits,Capacity,EnrolledCount,AvailableSeats,StudentId,StudentName,StudentEmail,StudentMobile\n");
        for (var dept : summary.getDepartments()) {
            for (var course : dept.getCourses()) {
                List<?> students = course.getEnrolledStudents();
                if (students == null || students.isEmpty()) {
                    appendCsvRow(csv, dept, course, null);
                } else {
                    for (Object s : students) {
                        appendCsvRow(csv, dept, course, (com.unigraph.model.Student) s);
                    }
                }
            }
        }
        return csv.toString();
    }

    private void appendCsvRow(StringBuilder csv, DepartmentReport dept, Object course, com.unigraph.model.Student student) {
        var c = (com.unigraph.model.report.CourseEnrollmentReport) course;
        csv.append(dept.getDepartmentId()).append(',')
                .append(csvSafe(dept.getDepartmentName())).append(',')
                .append(csvSafe(dept.getHead())).append(',')
                .append(c.getCourseId()).append(',')
                .append(csvSafe(c.getCourseName())).append(',')
                .append(c.getCredits()).append(',')
                .append(c.getCapacity()).append(',')
                .append(c.getEnrolledCount()).append(',')
                .append(c.getAvailableSeats()).append(',')
                .append(student != null ? student.getId() : "").append(',')
                .append(student != null ? csvSafe(student.getName()) : "").append(',')
                .append(student != null ? csvSafe(student.getEmail()) : "").append(',')
                .append(student != null ? csvSafe(student.getMobileNumber()) : "")
                .append('\n');
    }

    private String csvSafe(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        return escaped.contains(",") ? "\"" + escaped + "\"" : escaped;
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}//retun pdf: for montly report