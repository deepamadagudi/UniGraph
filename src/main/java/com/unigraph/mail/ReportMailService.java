package com.unigraph.mail;

import com.unigraph.model.Course;
import com.unigraph.model.Student;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import com.unigraph.model.Student;
import com.unigraph.model.Course;
import java.util.List;

@Slf4j
@Service
public class ReportMailService {

    private final JavaMailSender mailSender;

    @Value("${report.mail.from}")
    private String fromAddress;

    @Value("${report.mail.subject-prefix}")
    private String subjectPrefix;

    public ReportMailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;

    }


    public record Attachment(String fileName, byte[] content, String mimeType) {}

    public void sendReportEmail(String toAddresses, String subject, String htmlBody, List<Attachment> attachments) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            boolean hasAttachments = attachments != null && !attachments.isEmpty();
            MimeMessageHelper helper = new MimeMessageHelper(message, hasAttachments, "UTF-8");

            helper.setFrom(fromAddress);
            helper.setTo(toAddresses.split("\\s*,\\s*"));
            helper.setSubject(subjectPrefix + " " + subject);
            helper.setText(htmlBody, true);

            if (hasAttachments) {
                for (Attachment a : attachments) {
                    if (a.content() == null || a.content().length == 0) continue; // skip failed builds
                    helper.addAttachment(a.fileName(), new ByteArrayResource(a.content()), a.mimeType());
                }
            }

            mailSender.send(message);
            log.info("Report email sent to [{}] — subject: {}", toAddresses, subject);
        } catch (MessagingException e) {
            log.error("Failed to send report email to [{}]: {}", toAddresses, e.getMessage(), e);
        }
    }


//    public void sendStudentRegistrationEmail(Student student, List<Course> courses) {
//        log.info("Sending registration email to {}", student.getEmail());
//        log.info("Student Name: {}", student.getName());
//        log.info("Courses Count: {}", courses.size());
//        StringBuilder body = new StringBuilder();
//        body.append("<html><body>");
//        body.append("<h2>Registration Successful</h2>");
//        body.append("<p>Dear <b>").append(student.getName()).append("</b>,</p>");
//        body.append("<p>You have been successfully registered for the following course(s):</p>");
//        body.append("<table border='1' cellpadding='5' cellspacing='0'>");
//        body.append("<tr>")
//                .append("<th>Course</th>")
//                .append("<th>Department</th>")
//                .append("<th>Credits</th>")
//                .append("</tr>");
//        for (Course course : courses) {
//            body.append("<tr>")
//                    .append("<td>").append(course.getName()).append("</td>")
////                    .append("<td>").append(course.getDepartmentName()).append("</td>")
//                    .append("<td>").append(course.getDeptId()).append("</td>")
//                    .append("<td>").append(course.getCredits()).append("</td>")
//                    .append("</tr>");
//        }
//        body.append("</table>");
//        body.append("<br>");
//        body.append("<p>Regards,<br><b>UniGraph Team</b></p>");
//        body.append("</body></html>");
//        log.info("Email Body:\n{}", body.toString());
//        sendReportEmail(
//                student.getEmail(),
//                "Student Registration Successful",
//                body.toString(),
//                null
//        );
//    }

public void sendStudentRegistrationEmail(Student student, List<Course> courses) {
    try {
        log.info("Sending registration email to {}", student.getEmail());

        StringBuilder body = new StringBuilder();
        body.append("<html><body>");
        body.append("<h2>Registration Successful</h2>");
        body.append("<p>Dear <b>").append(student.getName()).append("</b>,</p>");
        body.append("<p>You have been successfully registered for the following course(s):</p>");
        body.append("<table border='1' cellpadding='5' cellspacing='0'>");
        body.append("<tr><th>Course</th><th>Credits</th></tr>");

        for (Course course : courses) {
            body.append("<tr>")
                    .append("<td>").append(course.getName()).append("</td>")
                    .append("<td>").append(course.getCredits()).append("</td>")
                    .append("</tr>");
        }
        body.append("</table>");
        body.append("</body></html>");
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
        helper.setFrom(fromAddress);
        helper.setTo(student.getEmail());
        helper.setSubject("Registration Successful");
        helper.setText(body.toString(), true);
        mailSender.send(message);
        log.info("Registration email sent to {}", student.getEmail());
    } catch (MessagingException e) {
        log.error("Failed to send registration email to {}: {}", student.getEmail(), e.getMessage(), e);
    }
}


}