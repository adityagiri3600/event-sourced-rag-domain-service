package com.eventrag.toydomain.events;

import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventService {
  private final EventRepository eventRepository;
  private final RsvpRepository rsvpRepository;

  public EventService(EventRepository eventRepository, RsvpRepository rsvpRepository) {
    this.eventRepository = eventRepository;
    this.rsvpRepository = rsvpRepository;
  }

  @Transactional
  public Event createEvent(String name, Instant startsAt) {
    return eventRepository.save(new Event(name, startsAt));
  }

  public long countEvents() {
    return eventRepository.count();
  }

  @Transactional
  public Rsvp createRsvp(UUID eventId, String attendeeName) {
    if (!eventRepository.existsById(eventId)) {
      throw new EventNotFoundException(eventId);
    }
    return rsvpRepository.save(new Rsvp(eventId, attendeeName, Instant.now()));
  }

  public long countAttendees(UUID eventId) {
    if (!eventRepository.existsById(eventId)) {
      throw new EventNotFoundException(eventId);
    }
    return rsvpRepository.countByEventId(eventId);
  }
}
