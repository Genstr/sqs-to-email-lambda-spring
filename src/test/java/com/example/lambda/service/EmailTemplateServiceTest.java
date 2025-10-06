package com.example.lambda.service;

import com.example.lambda.model.EmailEvent;
import org.apache.velocity.app.VelocityEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class EmailTemplateServiceTest {

    private EmailTemplateService service;

    @BeforeEach
    void setUp() {
        VelocityEngine ve = new VelocityEngine();
        ve.setProperty("resource.loaders", "classpath");
        ve.setProperty("resource.loader.classpath.class", "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        ve.init();
        service = new EmailTemplateService(ve);
    }

    @Test
    void rendersDefaultTemplate() {
        EmailEvent event = new EmailEvent();
        EmailEvent.Target target = new EmailEvent.Target();
        target.setSubject("Test Subject");
        target.setRecipients(List.of("a@example.com"));
        event.setTarget(target);
        event.setProperties(List.of(Map.of("Key1", "Value1"), Map.of("Key2", "Value2")));
        String html = service.render(event);
        assertThat(html).contains("<h1>Test Subject</h1>");
        assertThat(html).contains("Key1: Value1");
        assertThat(html).contains("Key2: Value2");
    }

    @Test
    void rendersAdHocTemplate() {
        EmailEvent event = new EmailEvent();
        EmailEvent.Target target = new EmailEvent.Target();
        target.setSubject("Dynamic");
        target.setRecipients(List.of("a@example.com"));
        event.setTarget(target);
        event.setProperties(List.of(Map.of("A", "B")));
        event.setTemplate("Subject is $subject and size is $properties.size()");
        String html = service.render(event);
        assertThat(html).contains("Subject is Dynamic");
        assertThat(html).contains("size is 1");
    }
}
