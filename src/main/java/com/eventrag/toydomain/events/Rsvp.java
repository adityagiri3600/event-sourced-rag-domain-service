package com.eventrag.toydomain.events;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rsvps")
public class Rsvp {
  @Id
  private UUID id;

  @Column(nullable = false)
  private UUID eventId;

  @Column(nullable = false)
  private String attendeeName;

  @Column(nullable = false)
  private Instant createdAt;

  protected Rsvp() {}

  public Rsvp(UUID id, UUID eventId, String attendeeName, Instant createdAt) {
    this.id = id;
    this.eventId = eventId;
    this.attendeeName = attendeeName;
    this.createdAt = createdAt;
  }

  public UUID getId() {
    return id;
  }

  public UUID getEventId() {
    return eventId;
  }

  public String getAttendeeName() {
    return attendeeName;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
