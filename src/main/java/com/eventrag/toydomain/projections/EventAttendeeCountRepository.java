package com.eventrag.toydomain.projections;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventAttendeeCountRepository extends JpaRepository<EventAttendeeCount, UUID> {}
