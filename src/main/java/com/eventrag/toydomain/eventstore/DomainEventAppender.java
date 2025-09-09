package com.eventrag.toydomain.eventstore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import com.eventrag.toydomain.outbox.OutboxEvent;
import com.eventrag.toydomain.outbox.OutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DomainEventAppender {
  private final DomainEventRepository domainEventRepository;
  private final OutboxEventRepository outboxEventRepository;
  private final ObjectMapper objectMapper;

  public DomainEventAppender(
      DomainEventRepository domainEventRepository,
      OutboxEventRepository outboxEventRepository,
      ObjectMapper objectMapper) {
    this.domainEventRepository = domainEventRepository;
    this.outboxEventRepository = outboxEventRepository;
    this.objectMapper = objectMapper;
  }

  @Transactional("eventStoreTransactionManager")
  public void append(
      UUID eventId,
      String aggregateType,
      UUID aggregateId,
      String eventType,
      Instant occurredAt,
      Object payload) {
    String json;
    try {
      json = objectMapper.writeValueAsString(payload);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to serialize domain event payload", e);
    }

    domainEventRepository.save(
        new DomainEvent(eventId, aggregateType, aggregateId, eventType, occurredAt, json));
    outboxEventRepository.save(
        new OutboxEvent(eventId, aggregateType, aggregateId, eventType, occurredAt, json));
  }

  public UUID append(String aggregateType, UUID aggregateId, String eventType, Object payload) {
    UUID eventId = UUID.randomUUID();
    append(eventId, aggregateType, aggregateId, eventType, Instant.now(), payload);
    return eventId;
  }
}
