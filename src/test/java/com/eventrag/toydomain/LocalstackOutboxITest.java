package com.eventrag.toydomain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.eventrag.toydomain.contracts.EventCreatedPayload;
import com.eventrag.toydomain.eventstore.DomainEventAppender;
import com.eventrag.toydomain.outbox.OutboxPublisher;
import com.eventrag.toydomain.outbox.OutboxSqsProperties;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;

@SpringBootTest
@ActiveProfiles("localstack")
@EnabledIfEnvironmentVariable(named = "LOCALSTACK_TESTS", matches = "true")
class LocalstackOutboxITest {
  @Autowired private DomainEventAppender domainEventAppender;
  @Autowired private OutboxPublisher outboxPublisher;
  @Autowired private SqsClient sqsClient;
  @Autowired private OutboxSqsProperties sqsProperties;

  @Test
  void outboxPublishesToSnsAndArrivesInSqs() {
    drainQueue();

    UUID eventId = UUID.randomUUID();
    Instant now = Instant.now();
    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "EventCreated",
        now,
        new EventCreatedPayload(eventId, "Localstack", now));

    outboxPublisher.publishPending();

    await()
        .atMost(Duration.ofSeconds(10))
        .untilAsserted(
            () -> {
              var receive =
                  sqsClient.receiveMessage(
                      ReceiveMessageRequest.builder()
                          .queueUrl(sqsProperties.queueUrl())
                          .waitTimeSeconds(1)
                          .maxNumberOfMessages(1)
                          .messageAttributeNames("All")
                          .build());
              assertThat(receive.messages()).isNotEmpty();
              var msg = receive.messages().get(0);
              assertThat(msg.messageAttributes().get("eventType").stringValue())
                  .isEqualTo("EventCreated");
              assertThat(msg.body()).contains("\"eventId\"", eventId.toString());

              sqsClient.deleteMessage(
                  DeleteMessageRequest.builder()
                      .queueUrl(sqsProperties.queueUrl())
                      .receiptHandle(msg.receiptHandle())
                      .build());
            });
  }

  private void drainQueue() {
    while (true) {
      var receive =
          sqsClient.receiveMessage(
              ReceiveMessageRequest.builder()
                  .queueUrl(sqsProperties.queueUrl())
                  .waitTimeSeconds(1)
                  .maxNumberOfMessages(10)
                  .build());
      if (receive.messages().isEmpty()) {
        return;
      }
      for (var msg : receive.messages()) {
        sqsClient.deleteMessage(
            DeleteMessageRequest.builder()
                .queueUrl(sqsProperties.queueUrl())
                .receiptHandle(msg.receiptHandle())
                .build());
      }
    }
  }
}
