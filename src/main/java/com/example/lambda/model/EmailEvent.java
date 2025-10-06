package com.example.lambda.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class EmailEvent {
    private String type;
    private Target target;
    private List<Map<String, String>> properties = new ArrayList<>();
    private String body; // optional raw body
    private String template; // optional template override

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Target getTarget() { return target; }
    public void setTarget(Target target) { this.target = target; }
    public List<Map<String, String>> getProperties() { return properties; }
    public void setProperties(List<Map<String, String>> properties) { this.properties = properties; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getTemplate() { return template; }
    public void setTemplate(String template) { this.template = template; }

    @JsonIgnore
    public boolean isValid() {
        if (target == null) return false;
        if (target.getSubject() == null || target.getSubject().isBlank()) return false;
        return target.getRecipients() != null && !target.getRecipients().isEmpty();
    }

    public static class Target {
        private List<String> recipients = new ArrayList<>();
        private List<String> copy = new ArrayList<>();
        private String subject;

        public List<String> getRecipients() { return recipients; }
        public void setRecipients(List<String> recipients) { this.recipients = recipients; }
        public List<String> getCopy() { return copy; }
        public void setCopy(List<String> copy) { this.copy = copy; }
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
    }
}
