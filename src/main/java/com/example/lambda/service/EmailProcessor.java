package com.example.lambda.service;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.example.lambda.model.EmailEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailProcessor {
    private static final Logger log = LoggerFactory.getLogger(EmailProcessor.class);
    private final ObjectMapper objectMapper;
    private final EmailTemplateService templateService;
    private final EmailSenderService senderService;

    public EmailProcessor(ObjectMapper objectMapper, EmailTemplateService templateService, EmailSenderService senderService) {
        this.objectMapper = objectMapper;
        this.templateService = templateService;
        this.senderService = senderService;
    }

    public void process(SQSEvent event) {
        if (event == null || event.getRecords() == null) {
            log.warn("Received null/empty SQS event");
            return;
        }
        log.info("Processing {} SQS messages", event.getRecords().size());
        event.getRecords().forEach(this::processMessage);
    }

    private void processMessage(SQSEvent.SQSMessage message) {
        String body = message.getBody();
        try {
            EmailEvent emailEvent = objectMapper.readValue(body, EmailEvent.class);
            if (!"email".equalsIgnoreCase(emailEvent.getType()) || !emailEvent.isValid()) {
                log.error("Invalid email event format: {}", body);
                return;
            }
            String rendered = templateService.render(emailEvent);
            senderService.send(emailEvent, rendered);
        } catch (Exception e) {
            log.error("Failed to process message: {} error: {}", body, e.getMessage());
        }
    }
}
