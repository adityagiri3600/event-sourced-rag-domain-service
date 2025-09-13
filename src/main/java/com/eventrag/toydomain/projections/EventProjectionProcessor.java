package com.eventrag.toydomain.projections;

import com.eventrag.toydomain.contracts.EventCreatedPayload;
import com.eventrag.toydomain.contracts.RsvpCreatedPayload;
import com.eventrag.toydomain.eventstore.DomainEvent;
import com.eventrag.toydomain.eventstore.DomainEventRepository;
import com.eventrag.toydomain.events.Event;
import com.eventrag.toydomain.events.EventRepository;
import com.eventrag.toydomain.events.Rsvp;
import com.eventrag.toydomain.events.RsvpRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventProjectionProcessor {
  private static final String PROJECTOR_NAME = "event-projections-v1";

  private final DomainEventRepository domainEventRepository;
  private final ProjectionCheckpointRepository checkpointRepository;
  private final EventRepository eventRepository;
  private final RsvpRepository rsvpRepository;
  private final EventAttendeeCountRepository attendeeCountRepository;
  private final ObjectMapper objectMapper;

  public EventProjectionProcessor(
      DomainEventRepository domainEventRepository,
      ProjectionCheckpointRepository checkpointRepository,
      EventRepository eventRepository,
      RsvpRepository rsvpRepository,
      EventAttendeeCountRepository attendeeCountRepository,
      ObjectMapper objectMapper) {
    this.domainEventRepository = domainEventRepository;
    this.checkpointRepository = checkpointRepository;
    this.eventRepository = eventRepository;
    this.rsvpRepository = rsvpRepository;
    this.attendeeCountRepository = attendeeCountRepository;
    this.objectMapper = objectMapper;
  }

  public void catchUpNow() {
    while (true) {
      long lastSeq = checkpointRepository.findById(PROJECTOR_NAME).map(ProjectionCheckpoint::getLastSeq).orElse(0L);
      List<DomainEvent> batch = domainEventRepository.findTop100BySeqGreaterThanOrderBySeqAsc(lastSeq);
      if (batch.isEmpty()) {
        return;
      }
      applyBatch(batch);
    }
  }

  @Transactional("projectionsTransactionManager")
  protected void applyBatch(List<DomainEvent> batch) {
    ProjectionCheckpoint checkpoint =
        checkpointRepository
            .findById(PROJECTOR_NAME)
            .orElseGet(() -> new ProjectionCheckpoint(PROJECTOR_NAME, 0L));
    java.util.HashSet<UUID> eventIdsSeen = new java.util.HashSet<>();
    java.util.HashSet<UUID> rsvpIdsSeen = new java.util.HashSet<>();

    for (DomainEvent e : batch) {
      if (e.getSeq() == null || e.getSeq() <= checkpoint.getLastSeq()) {
        continue;
      }

      switch (e.getEventType()) {
        case "EventCreated" -> applyEventCreated(e, eventIdsSeen);
        case "RsvpCreated" -> applyRsvpCreated(e, rsvpIdsSeen);
        default -> {
          // Unknown event types are ignored so we can evolve the event stream safely.
        }
      }

      checkpoint.setLastSeq(e.getSeq());
    }

    checkpointRepository.save(checkpoint);
  }

  private void applyEventCreated(DomainEvent e, java.util.Set<UUID> eventIdsSeen) {
    EventCreatedPayload payload = readPayload(e, EventCreatedPayload.class);
    if (!eventIdsSeen.add(payload.eventId())) {
      return;
    }
    if (eventRepository.existsById(payload.eventId())) {
      return;
    }

    eventRepository.save(new Event(payload.eventId(), payload.name(), payload.startsAt()));
    attendeeCountRepository.save(new EventAttendeeCount(payload.eventId(), 0L));
  }

  private void applyRsvpCreated(DomainEvent e, java.util.Set<UUID> rsvpIdsSeen) {
    RsvpCreatedPayload payload = readPayload(e, RsvpCreatedPayload.class);
    if (!rsvpIdsSeen.add(payload.rsvpId())) {
      return;
    }
    if (rsvpRepository.existsById(payload.rsvpId())) {
      return;
    }

    rsvpRepository.save(new Rsvp(payload.rsvpId(), payload.eventId(), payload.attendeeName(), payload.createdAt()));

    EventAttendeeCount counts =
        attendeeCountRepository
            .findById(payload.eventId())
            .orElseGet(() -> attendeeCountRepository.save(new EventAttendeeCount(payload.eventId(), 0L)));
    counts.increment();
    attendeeCountRepository.save(counts);
  }

  private <T> T readPayload(DomainEvent e, Class<T> cls) {
    try {
      return objectMapper.readValue(e.getPayloadJson(), cls);
    } catch (JsonProcessingException ex) {
      throw new IllegalStateException(
          "Failed to deserialize domain event payload for " + e.getEventType() + " seq=" + e.getSeq(), ex);
    }
  }
}
