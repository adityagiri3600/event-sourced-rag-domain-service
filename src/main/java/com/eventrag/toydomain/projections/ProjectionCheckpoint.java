package com.eventrag.toydomain.projections;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "projection_checkpoints")
public class ProjectionCheckpoint {
  @Id
  private String projector;

  @Column(nullable = false)
  private long lastSeq;

  protected ProjectionCheckpoint() {}

  public ProjectionCheckpoint(String projector, long lastSeq) {
    this.projector = projector;
    this.lastSeq = lastSeq;
  }

  public String getProjector() {
    return projector;
  }

  public long getLastSeq() {
    return lastSeq;
  }

  public void setLastSeq(long lastSeq) {
    this.lastSeq = lastSeq;
  }
}
