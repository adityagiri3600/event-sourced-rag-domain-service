package com.eventrag.toydomain.outbox;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.aws.sns")
public record OutboxPublisherProperties(String topicArn) {}
