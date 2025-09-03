package com.eventrag.toydomain.eventstore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "domain_events")
public class DomainEvent {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long seq;

  @Column(nullable = false, unique = true)
  private UUID eventId;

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

  protected DomainEvent() {}

  public DomainEvent(
      UUID eventId,
      String aggregateType,
      UUID aggregateId,
      String eventType,
      Instant occurredAt,
      String payloadJson) {
    this.eventId = eventId;
    this.aggregateType = aggregateType;
    this.aggregateId = aggregateId;
    this.eventType = eventType;
    this.occurredAt = occurredAt;
    this.payloadJson = payloadJson;
  }

  public Long getSeq() {
    return seq;
  }

  public UUID getEventId() {
    return eventId;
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
}
