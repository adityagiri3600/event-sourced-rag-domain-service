package com.eventrag.toydomain.eventstore;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DomainEventRepository extends JpaRepository<DomainEvent, Long> {
  boolean existsByEventId(UUID eventId);
}
