package com.eventrag.toydomain.projections;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "event_attendee_counts")
public class EventAttendeeCount {
  @Id
  private UUID eventId;

  @Column(nullable = false)
  private long attendeeCount;

  protected EventAttendeeCount() {}

  public EventAttendeeCount(UUID eventId, long attendeeCount) {
    this.eventId = eventId;
    this.attendeeCount = attendeeCount;
  }

  public UUID getEventId() {
    return eventId;
  }

  public long getAttendeeCount() {
    return attendeeCount;
  }

  public void increment() {
    this.attendeeCount += 1;
  }
}
