package com.eventrag.toydomain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.eventrag.toydomain.contracts.EventCreatedPayload;
import com.eventrag.toydomain.eventstore.DomainEventAppender;
import com.eventrag.toydomain.outbox.OutboxPublisher;
import com.eventrag.toydomain.outbox.OutboxSqsProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;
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
  @Autowired private ObjectMapper objectMapper;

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
              var extracted = extractEvent(msg);
              assertThat(extracted.eventType()).isEqualTo("EventCreated");
              assertThat(extracted.payload().get("eventId").asText()).isEqualTo(eventId.toString());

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

  private ExtractedEvent extractEvent(Message msg) throws Exception {
    String eventType = null;
    if (msg.messageAttributes() != null && msg.messageAttributes().get("eventType") != null) {
      eventType = msg.messageAttributes().get("eventType").stringValue();
    }

    JsonNode payloadNode;
    JsonNode root = objectMapper.readTree(msg.body());
    if (root.has("Message")) {
      String payloadJson = root.get("Message").asText();
      payloadNode = objectMapper.readTree(payloadJson);
      if (eventType == null && root.has("MessageAttributes")) {
        JsonNode attrs = root.get("MessageAttributes");
        JsonNode eventTypeNode = attrs.path("eventType").path("Value");
        if (!eventTypeNode.isMissingNode()) {
          eventType = eventTypeNode.asText();
        }
      }
    } else {
      payloadNode = root;
    }

    return new ExtractedEvent(eventType, payloadNode);
  }

  private record ExtractedEvent(String eventType, JsonNode payload) {}
}
