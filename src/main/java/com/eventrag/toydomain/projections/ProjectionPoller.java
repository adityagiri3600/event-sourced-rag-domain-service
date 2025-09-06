package com.eventrag.toydomain.projections;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProjectionPoller {
  private final EventProjectionProcessor projectionProcessor;

  public ProjectionPoller(EventProjectionProcessor projectionProcessor) {
    this.projectionProcessor = projectionProcessor;
  }

  @Scheduled(
      fixedDelayString = "${app.projections.poller.fixedDelay:250}",
      initialDelayString = "${app.projections.poller.initialDelay:250}")
  public void poll() {
    projectionProcessor.catchUpNow();
  }
}
