package com.example.lambda.model;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

public class EmailEventValidationTest {

    @Test
    void validWhenSubjectAndRecipientsPresent() {
        EmailEvent e = new EmailEvent();
        EmailEvent.Target t = new EmailEvent.Target();
        t.setSubject("S");
        t.setRecipients(List.of("a@example.com"));
        e.setTarget(t);
        assertThat(e.isValid()).isTrue();
    }

    @Test
    void invalidWhenNoRecipients() {
        EmailEvent e = new EmailEvent();
        EmailEvent.Target t = new EmailEvent.Target();
        t.setSubject("S");
        e.setTarget(t);
        assertThat(e.isValid()).isFalse();
    }

    @Test
    void invalidWhenNoSubject() {
        EmailEvent e = new EmailEvent();
        EmailEvent.Target t = new EmailEvent.Target();
        t.setRecipients(List.of("a@example.com"));
        e.setTarget(t);
        assertThat(e.isValid()).isFalse();
    }
}
