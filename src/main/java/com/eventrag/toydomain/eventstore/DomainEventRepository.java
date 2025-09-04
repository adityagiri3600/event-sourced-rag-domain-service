package com.eventrag.toydomain.eventstore;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainEventRepository extends JpaRepository<DomainEvent, Long> {
  boolean existsByEventId(UUID eventId);

  boolean existsByAggregateTypeAndAggregateIdAndEventType(
      String aggregateType, UUID aggregateId, String eventType);

  List<DomainEvent> findTop100BySeqGreaterThanOrderBySeqAsc(long seq);
}
