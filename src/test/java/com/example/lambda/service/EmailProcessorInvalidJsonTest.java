package com.example.lambda.service;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;

public class EmailProcessorInvalidJsonTest {
    private ObjectMapper objectMapper;
    private EmailTemplateService templateService;
    private EmailSenderService senderService;
    private EmailProcessor processor;

    @BeforeEach
    void setup() {
        objectMapper = new ObjectMapper();
        templateService = Mockito.mock(EmailTemplateService.class);
        senderService = Mockito.mock(EmailSenderService.class);
        processor = new EmailProcessor(objectMapper, templateService, senderService);
    }

    @Test
    void invalidJsonDoesNotInvokeServices() {
        SQSEvent event = new SQSEvent();
        SQSEvent.SQSMessage msg = new SQSEvent.SQSMessage();
        msg.setBody("{not valid json");
        event.setRecords(List.of(msg));
        processor.process(event);
        verifyNoInteractions(templateService, senderService);
    }
}
