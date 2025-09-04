package com.eventrag.toydomain.events;

import com.eventrag.toydomain.contracts.EventCreatedPayload;
import com.eventrag.toydomain.contracts.RsvpCreatedPayload;
import com.eventrag.toydomain.eventstore.DomainEventAppender;
import com.eventrag.toydomain.eventstore.DomainEventRepository;
import com.eventrag.toydomain.projections.EventAttendeeCountRepository;
import com.eventrag.toydomain.projections.EventProjectionProcessor;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class EventService {
  private final DomainEventAppender domainEventAppender;
  private final DomainEventRepository domainEventRepository;
  private final EventProjectionProcessor projectionProcessor;

  private final EventRepository eventRepository;
  private final EventAttendeeCountRepository attendeeCountRepository;

  public EventService(
      DomainEventAppender domainEventAppender,
      DomainEventRepository domainEventRepository,
      EventProjectionProcessor projectionProcessor,
      EventRepository eventRepository,
      EventAttendeeCountRepository attendeeCountRepository) {
    this.domainEventAppender = domainEventAppender;
    this.domainEventRepository = domainEventRepository;
    this.projectionProcessor = projectionProcessor;
    this.eventRepository = eventRepository;
    this.attendeeCountRepository = attendeeCountRepository;
  }

  public Event createEvent(String name, Instant startsAt) {
    UUID eventId = UUID.randomUUID();
    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "EventCreated",
        Instant.now(),
        new EventCreatedPayload(eventId, name, startsAt));

    // Projection updates are not atomic with the event store, but they are rebuildable.
    projectionProcessor.catchUpNow();

    return eventRepository.findById(eventId).orElseThrow(() -> new IllegalStateException("Projection missing for event " + eventId));
  }

  public long countEvents() {
    return eventRepository.count();
  }

  public Rsvp createRsvp(UUID eventId, String attendeeName) {
    boolean eventExists =
        domainEventRepository.existsByAggregateTypeAndAggregateIdAndEventType(
            "Event", eventId, "EventCreated");
    if (!eventExists) {
      throw new EventNotFoundException(eventId);
    }

    UUID rsvpId = UUID.randomUUID();
    Instant createdAt = Instant.now();
    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "RsvpCreated",
        createdAt,
        new RsvpCreatedPayload(rsvpId, eventId, attendeeName, createdAt));

    projectionProcessor.catchUpNow();

    // This is projection state; it's safe to treat missing as a bug for now.
    return new Rsvp(rsvpId, eventId, attendeeName, createdAt);
  }

  public long countAttendees(UUID eventId) {
    boolean eventExists =
        domainEventRepository.existsByAggregateTypeAndAggregateIdAndEventType(
            "Event", eventId, "EventCreated");
    if (!eventExists) {
      throw new EventNotFoundException(eventId);
    }

    return attendeeCountRepository.findById(eventId).map(c -> c.getAttendeeCount()).orElse(0L);
  }
}
