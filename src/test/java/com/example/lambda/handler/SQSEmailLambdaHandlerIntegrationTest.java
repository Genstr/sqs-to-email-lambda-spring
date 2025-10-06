package com.example.lambda.handler;

import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.example.lambda.LambdaApplication;
import com.example.lambda.model.EmailEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import software.amazon.awssdk.services.ses.SesClient;
import software.amazon.awssdk.services.ses.model.SendEmailRequest;
import software.amazon.awssdk.services.ses.model.SendEmailResponse;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class SQSEmailLambdaHandlerIntegrationTest {

    private SesClient sesClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        sesClient = Mockito.mock(SesClient.class);
    }

    @Test
    void processesMultipleMessagesWithOneInvalid() throws Exception {
        ApplicationContextRunner contextRunner = new ApplicationContextRunner()
                .withBean(SesClient.class, () -> sesClient)
                .withUserConfiguration(LambdaApplication.class);

        when(sesClient.sendEmail(any(SendEmailRequest.class)))
                .thenReturn(SendEmailResponse.builder().messageId("mid-1").build());

        contextRunner.run(context -> {
            SQSEmailLambdaHandler handler = new SQSEmailLambdaHandler(context);
            SQSEvent event = new SQSEvent();
            EmailEvent valid = new EmailEvent();
            EmailEvent.Target target = new EmailEvent.Target();
            target.setSubject("Subj");
            target.setRecipients(List.of("a@example.com"));
            valid.setTarget(target);
            valid.setType("email");
            valid.setProperties(List.of(Map.of("K1","V1")));
            String validJson = mapper.writeValueAsString(valid);

            SQSEvent.SQSMessage msg1 = new SQSEvent.SQSMessage();
            msg1.setBody(validJson);
            SQSEvent.SQSMessage msg2 = new SQSEvent.SQSMessage();
            msg2.setBody("{invalid json");
            event.setRecords(List.of(msg1, msg2));

            handler.handleRequest(event, null);
            verify(sesClient, times(1)).sendEmail(any(SendEmailRequest.class));
        });
    }
}
