package com.example.lambda.service;

import com.example.lambda.model.EmailEvent;
import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class EmailTemplateServiceFallbackTest {
    private EmailTemplateService service;

    @BeforeEach
    void init() {
        VelocityEngine ve = new VelocityEngine();
        ve.setProperty("resource.loaders", "classpath");
        ve.setProperty("resource.loader.classpath.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        ve.init();
        service = new EmailTemplateService(ve);
    }

    @Test
    void fallsBackWhenAdHocTemplateInvalid() {
        EmailEvent event = new EmailEvent();
        EmailEvent.Target target = new EmailEvent.Target();
        target.setSubject("SubjectX");
        target.setRecipients(List.of("a@example.com"));
        event.setTarget(target);
        event.setTemplate("#foreach($x in ) $x #end"); // invalid syntax
        String html = service.render(event);
        assertThat(html).contains("<h1>SubjectX</h1>");
    }
}
