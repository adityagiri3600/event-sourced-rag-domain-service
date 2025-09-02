package com.eventrag.toydomain.events;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RsvpRepository extends JpaRepository<Rsvp, UUID> {
  long countByEventId(UUID eventId);
}
