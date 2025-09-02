package com.eventrag.toydomain.events;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events")
public class EventController {
  private final EventService eventService;

  public EventController(EventService eventService) {
    this.eventService = eventService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EventResponse createEvent(@Valid @RequestBody EventRequest request) {
    Event event = eventService.createEvent(request.name(), request.startsAt());
    return new EventResponse(event.getId(), event.getName(), event.getStartsAt());
  }

  @GetMapping("/count")
  public CountResponse countEvents() {
    return new CountResponse(eventService.countEvents());
  }

  @PostMapping("/{eventId}/rsvps")
  @ResponseStatus(HttpStatus.CREATED)
  public RsvpResponse createRsvp(
      @PathVariable UUID eventId, @Valid @RequestBody RsvpRequest request) {
    Rsvp rsvp = eventService.createRsvp(eventId, request.attendeeName());
    return new RsvpResponse(rsvp.getId(), rsvp.getEventId(), rsvp.getAttendeeName(), rsvp.getCreatedAt());
  }

  @GetMapping("/{eventId}/attendee-count")
  public CountResponse countAttendees(@PathVariable UUID eventId) {
    return new CountResponse(eventService.countAttendees(eventId));
  }

  public record EventRequest(@NotBlank String name, Instant startsAt) {}

  public record EventResponse(UUID id, String name, Instant startsAt) {}

  public record RsvpRequest(@NotBlank String attendeeName) {}

  public record RsvpResponse(UUID id, UUID eventId, String attendeeName, Instant createdAt) {}

  public record CountResponse(@NotNull Long count) {}
}
