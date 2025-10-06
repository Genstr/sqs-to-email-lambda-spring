package com.example.lambda.service;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.example.lambda.model.EmailEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class EmailProcessorTest {

    private ObjectMapper objectMapper;
    private EmailTemplateService templateService;
    private EmailSenderService senderService;
    private EmailProcessor processor;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        templateService = Mockito.mock(EmailTemplateService.class);
        senderService = Mockito.mock(EmailSenderService.class);
        processor = new EmailProcessor(objectMapper, templateService, senderService);
    }

    @Test
    void processesValidMessage() throws Exception {
        EmailEvent event = new EmailEvent();
        EmailEvent.Target target = new EmailEvent.Target();
        target.setSubject("Hello");
        target.setRecipients(List.of("a@example.com"));
        event.setTarget(target);
        event.setType("email");
        event.setProperties(List.of(Map.of("K","V")));
        String json = objectMapper.writeValueAsString(event);

        SQSEvent sqsEvent = new SQSEvent();
        SQSEvent.SQSMessage msg = new SQSEvent.SQSMessage();
        msg.setBody(json);
        sqsEvent.setRecords(List.of(msg));

        when(templateService.render(any())).thenReturn("HTML");

        processor.process(sqsEvent);

        verify(templateService, times(1)).render(any());
        verify(senderService, times(1)).send(any(), eq("HTML"));
    }

    @Test
    void skipsInvalidMessage() throws Exception {
        SQSEvent sqsEvent = new SQSEvent();
        SQSEvent.SQSMessage msg = new SQSEvent.SQSMessage();
        msg.setBody("{\"type\":\"email\",\"target\":{}}" ); // missing recipients & subject
        sqsEvent.setRecords(List.of(msg));

        processor.process(sqsEvent);
        verifyNoInteractions(templateService, senderService);
    }
}
