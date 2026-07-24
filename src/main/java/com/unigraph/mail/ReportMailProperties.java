package com.unigraph.mail;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "report.mail")
public class ReportMailProperties {
    private List<String> managementRecipients;
    private Map<Long, String> departmentRecipients;

    public String managementRecipientsCsv() {
        return String.join(",", managementRecipients);
    }
}