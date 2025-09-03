package com.eventrag.toydomain.eventstore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class DomainEventAppender {
  private final DomainEventRepository domainEventRepository;
  private final ObjectMapper objectMapper;

  public DomainEventAppender(DomainEventRepository domainEventRepository, ObjectMapper objectMapper) {
    this.domainEventRepository = domainEventRepository;
    this.objectMapper = objectMapper;
  }

  public void append(String aggregateType, UUID aggregateId, String eventType, Object payload) {
    UUID eventId = UUID.randomUUID();
    String json;
    try {
      json = objectMapper.writeValueAsString(payload);
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Failed to serialize domain event payload", e);
    }

    domainEventRepository.save(
        new DomainEvent(eventId, aggregateType, aggregateId, eventType, Instant.now(), json));
  }
}
