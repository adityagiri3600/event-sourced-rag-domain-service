package com.eventrag.toydomain.outbox;

import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Component
@ConditionalOnProperty(
    name = "app.outbox.publisher.enabled",
    havingValue = "true",
    matchIfMissing = true)
public class OutboxPublisher {
  private final OutboxEventRepository outboxEventRepository;
  private final SnsClient snsClient;
  private final String topicArn;

  public OutboxPublisher(
      OutboxEventRepository outboxEventRepository,
      SnsClient snsClient,
      OutboxPublisherProperties properties) {
    this.outboxEventRepository = outboxEventRepository;
    this.snsClient = snsClient;
    this.topicArn = properties.topicArn();
  }

  @Scheduled(
      fixedDelayString = "${app.outbox.publisher.fixedDelay:500}",
      initialDelayString = "${app.outbox.publisher.initialDelay:500}")
  @Transactional("eventStoreTransactionManager")
  public void publishPending() {
    for (OutboxEvent event : outboxEventRepository.findTop50ByPublishedAtIsNullOrderByOccurredAtAsc()) {
      PublishRequest request =
          PublishRequest.builder()
              .topicArn(topicArn)
              .message(event.getPayloadJson())
              .messageAttributes(
                  java.util.Map.of(
                      "aggregateType",
                          software.amazon.awssdk.services.sns.model.MessageAttributeValue.builder()
                              .dataType("String")
                              .stringValue(event.getAggregateType())
                              .build(),
                      "aggregateId",
                          software.amazon.awssdk.services.sns.model.MessageAttributeValue.builder()
                              .dataType("String")
                              .stringValue(event.getAggregateId().toString())
                              .build(),
                      "eventType",
                          software.amazon.awssdk.services.sns.model.MessageAttributeValue.builder()
                              .dataType("String")
                              .stringValue(event.getEventType())
                              .build()))
              .build();

      snsClient.publish(request);
      event.markPublished(Instant.now());
      outboxEventRepository.save(event);
    }
  }
}
