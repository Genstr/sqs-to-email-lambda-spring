package com.example.lambda.handler;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.example.lambda.LambdaApplication;
import com.example.lambda.service.EmailProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;

public class SQSEmailLambdaHandler implements RequestHandler<SQSEvent, Void> {
    private static final Logger log = LoggerFactory.getLogger(SQSEmailLambdaHandler.class);
    private static ApplicationContext context;
    private static EmailProcessor processor;

    public SQSEmailLambdaHandler() {
        initContext();
    }

    // For tests
    SQSEmailLambdaHandler(ApplicationContext ctx) {
        context = ctx;
        processor = ctx.getBean(EmailProcessor.class);
    }

    private static synchronized void initContext() {
        if (context == null) {
            log.info("Bootstrapping Spring context for Lambda");
            context = SpringApplication.run(LambdaApplication.class);
            processor = context.getBean(EmailProcessor.class);
        }
    }

    @Override
    public Void handleRequest(SQSEvent input, Context context) {
        processor.process(input);
        return null; // Always succeed to avoid retries on individual malformed messages
    }
}
