package com.eventrag.toydomain.events;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "events")
public class Event {
  @Id
  private UUID id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = true)
  private Instant startsAt;

  protected Event() {}

  public Event(UUID id, String name, Instant startsAt) {
    this.id = id;
    this.name = name;
    this.startsAt = startsAt;
  }

  public UUID getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public Instant getStartsAt() {
    return startsAt;
  }
}
