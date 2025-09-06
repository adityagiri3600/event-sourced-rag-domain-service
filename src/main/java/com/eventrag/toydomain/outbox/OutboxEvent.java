package com.eventrag.toydomain.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {
  @Id
  private UUID id;

  @Column(nullable = false)
  private String aggregateType;

  @Column(nullable = false)
  private UUID aggregateId;

  @Column(nullable = false)
  private String eventType;

  @Column(nullable = false)
  private Instant occurredAt;

  @Column(nullable = false, columnDefinition = "TEXT")
  private String payloadJson;

  @Column(nullable = true)
  private Instant publishedAt;

  protected OutboxEvent() {}

  public OutboxEvent(
      UUID id,
      String aggregateType,
      UUID aggregateId,
      String eventType,
      Instant occurredAt,
      String payloadJson) {
    this.id = id;
    this.aggregateType = aggregateType;
    this.aggregateId = aggregateId;
    this.eventType = eventType;
    this.occurredAt = occurredAt;
    this.payloadJson = payloadJson;
  }

  public UUID getId() {
    return id;
  }

  public String getAggregateType() {
    return aggregateType;
  }

  public UUID getAggregateId() {
    return aggregateId;
  }

  public String getEventType() {
    return eventType;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }

  public String getPayloadJson() {
    return payloadJson;
  }

  public Instant getPublishedAt() {
    return publishedAt;
  }

  public void markPublished(Instant publishedAt) {
    this.publishedAt = publishedAt;
  }
}
