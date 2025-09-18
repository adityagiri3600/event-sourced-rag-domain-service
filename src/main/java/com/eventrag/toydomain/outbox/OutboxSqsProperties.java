package com.eventrag.toydomain.outbox;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.aws.sqs")
public record OutboxSqsProperties(String queueUrl) {}
