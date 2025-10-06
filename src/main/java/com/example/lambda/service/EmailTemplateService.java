package com.example.lambda.service;

import com.example.lambda.model.EmailEvent;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmailTemplateService {
    private static final Logger log = LoggerFactory.getLogger(EmailTemplateService.class);
    private final VelocityEngine velocityEngine;
    private static final String DEFAULT_TEMPLATE_PATH = "templates/email-default.vm";

    public EmailTemplateService(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }

    public String render(EmailEvent event) {
        String templateString = event.getTemplate();
        if (templateString != null && !templateString.isBlank()) {
            // Use ad-hoc template
            return renderAdHocTemplate(event, templateString);
        }
        Template template = velocityEngine.getTemplate(DEFAULT_TEMPLATE_PATH, "UTF-8");
        VelocityContext ctx = buildContext(event);
        StringWriter writer = new StringWriter();
        template.merge(ctx, writer);
        return writer.toString();
    }

    private String renderAdHocTemplate(EmailEvent event, String templateString) {
        VelocityContext ctx = buildContext(event);
        StringWriter writer = new StringWriter();
        try {
            velocityEngine.evaluate(ctx, writer, "adHocTemplate", templateString);
            return writer.toString();
        } catch (Exception e) {
            log.error("Failed to render ad-hoc template, falling back to default: {}", e.getMessage());
            return render(new EmailEvent() {{
                setTarget(event.getTarget());
                setProperties(event.getProperties());
            }});
        }
    }

    private VelocityContext buildContext(EmailEvent event) {
        VelocityContext ctx = new VelocityContext();
        ctx.put("subject", event.getTarget().getSubject());
        List<String> flattenedProps = event.getProperties().stream()
                .flatMap(m -> m.entrySet().stream())
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.toList());
        ctx.put("properties", flattenedProps);
        return ctx;
    }
}
