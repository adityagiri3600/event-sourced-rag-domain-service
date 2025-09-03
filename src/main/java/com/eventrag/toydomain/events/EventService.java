package com.eventrag.toydomain.events;

import java.time.Instant;
import java.util.UUID;
import com.eventrag.toydomain.eventstore.DomainEventAppender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
  private final EventRepository eventRepository;
  private final RsvpRepository rsvpRepository;
  private final DomainEventAppender domainEventAppender;

  public EventService(
      EventRepository eventRepository,
      RsvpRepository rsvpRepository,
      DomainEventAppender domainEventAppender) {
    this.eventRepository = eventRepository;
    this.rsvpRepository = rsvpRepository;
    this.domainEventAppender = domainEventAppender;
  }

  @Transactional
  public Event createEvent(String name, Instant startsAt) {
    Event event = eventRepository.save(new Event(name, startsAt));
    domainEventAppender.append(
        "Event",
        event.getId(),
        "EventCreated",
        new EventCreated(event.getId(), event.getName(), event.getStartsAt()));
    return event;
  }

  public long countEvents() {
    return eventRepository.count();
  }

  @Transactional
  public Rsvp createRsvp(UUID eventId, String attendeeName) {
    if (!eventRepository.existsById(eventId)) {
      throw new EventNotFoundException(eventId);
    }
    Rsvp rsvp = rsvpRepository.save(new Rsvp(eventId, attendeeName, Instant.now()));
    domainEventAppender.append(
        "Event",
        eventId,
        "RsvpCreated",
        new RsvpCreated(rsvp.getId(), rsvp.getEventId(), rsvp.getAttendeeName(), rsvp.getCreatedAt()));
    return rsvp;
  }

  public long countAttendees(UUID eventId) {
    if (!eventRepository.existsById(eventId)) {
      throw new EventNotFoundException(eventId);
    }
    return rsvpRepository.countByEventId(eventId);
  }

  record EventCreated(UUID eventId, String name, Instant startsAt) {}

  record RsvpCreated(UUID rsvpId, UUID eventId, String attendeeName, Instant createdAt) {}
}
