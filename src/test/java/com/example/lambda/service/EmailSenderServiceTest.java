package com.example.lambda.service;

import com.example.lambda.model.EmailEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendEmailResponse;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class EmailSenderServiceTest {

    private SesClient sesClient;
    private EmailSenderService service;

    @BeforeEach
    void setup() {
        sesClient = mock(SesClient.class);
        service = new EmailSenderService(sesClient);
    }

    @Test
    void sendsEmail() {
        EmailEvent event = new EmailEvent();
        EmailEvent.Target target = new EmailEvent.Target();
        target.setRecipients(List.of("to@example.com"));
        target.setCopy(List.of("cc@example.com"));
        target.setSubject("Subject");
        event.setTarget(target);
        event.setType("email");
        event.setProperties(List.of(Map.of("K","V")));

        when(sesClient.sendEmail(any(SendEmailRequest.class))).thenReturn(SendEmailResponse.builder().messageId("abc123").build());

        service.send(event, "<h1>HTML</h1>");

        ArgumentCaptor<SendEmailRequest> captor = ArgumentCaptor.forClass(SendEmailRequest.class);
        verify(sesClient).sendEmail(captor.capture());
        SendEmailRequest req = captor.getValue();
        assertThat(req.message().subject().data()).isEqualTo("Subject");
        assertThat(req.destination().toAddresses()).containsExactly("to@example.com");
        assertThat(req.destination().ccAddresses()).containsExactly("cc@example.com");
    }
}
