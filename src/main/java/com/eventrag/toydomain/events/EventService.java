package com.eventrag.toydomain.events;

import com.eventrag.toydomain.contracts.EventCreatedPayload;
import com.eventrag.toydomain.contracts.RsvpCreatedPayload;
import com.eventrag.toydomain.eventstore.DomainEventAppender;
import com.eventrag.toydomain.eventstore.DomainEventRepository;
import com.eventrag.toydomain.projections.EventAttendeeCountRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class EventService {
  private final DomainEventAppender domainEventAppender;
  private final DomainEventRepository domainEventRepository;

  private final EventRepository eventRepository;
  private final EventAttendeeCountRepository attendeeCountRepository;

  public EventService(
      DomainEventAppender domainEventAppender,
      DomainEventRepository domainEventRepository,
      EventRepository eventRepository,
      EventAttendeeCountRepository attendeeCountRepository) {
    this.domainEventAppender = domainEventAppender;
    this.domainEventRepository = domainEventRepository;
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

    long deadline = System.currentTimeMillis() + 5000;
    while (System.currentTimeMillis() < deadline) {
      var projected = eventRepository.findById(eventId);
      if (projected.isPresent()) {
        return projected.get();
      }
      try {
        Thread.sleep(25);
      } catch (InterruptedException ie) {
        Thread.currentThread().interrupt();
        break;
      }
    }
    throw new IllegalStateException("Projection missing for event " + eventId);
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

    // This is projection state; we return the command intent for now.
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
