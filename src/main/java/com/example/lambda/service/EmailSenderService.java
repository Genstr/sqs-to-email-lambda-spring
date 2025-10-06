package com.example.lambda.service;

import com.example.lambda.model.EmailEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.Body;
import software.amazon.awssdk.services.ses.model.Content;
import software.amazon.awssdk.services.ses.model.Destination;
import software.amazon.awssdk.services.ses.model.Message;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendEmailResponse;

@Service
public class EmailSenderService {
    private static final Logger log = LoggerFactory.getLogger(EmailSenderService.class);
    private final SesClient sesClient;

    public EmailSenderService(SesClient sesClient) {
        this.sesClient = sesClient;
    }

    public void send(EmailEvent event, String htmlBody) {
        Destination destination = Destination.builder()
                .toAddresses(event.getTarget().getRecipients())
                .ccAddresses(event.getTarget().getCopy())
                .build();

        Content subject = Content.builder().data(event.getTarget().getSubject()).charset("UTF-8").build();
        Content html = Content.builder().data(htmlBody).charset("UTF-8").build();
        Body body = Body.builder().html(html).build();
        Message message = Message.builder().subject(subject).body(body).build();

        SendEmailRequest request = SendEmailRequest.builder()
                .destination(destination)
                .message(message)
                .source(System.getenv().getOrDefault("EMAIL_SOURCE", event.getTarget().getRecipients().get(0)))
                .build();

        log.info("Sending email to {} with subject '{}'", event.getTarget().getRecipients(), event.getTarget().getSubject());
        SendEmailResponse response = sesClient.sendEmail(request);
        log.info("SES message id: {}", response.messageId());
    }
}
