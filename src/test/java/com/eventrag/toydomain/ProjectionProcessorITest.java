package com.eventrag.toydomain;

import static org.assertj.core.api.Assertions.assertThat;

import com.eventrag.toydomain.contracts.EventCreatedPayload;
import com.eventrag.toydomain.contracts.RsvpCreatedPayload;
import com.eventrag.toydomain.eventstore.DomainEventAppender;
import com.eventrag.toydomain.eventstore.DomainEventRepository;
import com.eventrag.toydomain.events.EventRepository;
import com.eventrag.toydomain.events.RsvpRepository;
import com.eventrag.toydomain.outbox.OutboxEventRepository;
import com.eventrag.toydomain.projections.EventAttendeeCountRepository;
import com.eventrag.toydomain.projections.EventProjectionProcessor;
import com.eventrag.toydomain.projections.ProjectionCheckpointRepository;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ProjectionProcessorITest {
  @Autowired private DomainEventAppender domainEventAppender;
  @Autowired private DomainEventRepository domainEventRepository;
  @Autowired private OutboxEventRepository outboxEventRepository;

  @Autowired private EventProjectionProcessor projectionProcessor;
  @Autowired private ProjectionCheckpointRepository checkpointRepository;
  @Autowired private EventRepository eventRepository;
  @Autowired private RsvpRepository rsvpRepository;
  @Autowired private EventAttendeeCountRepository attendeeCountRepository;

  @BeforeEach
  void resetStores() {
    checkpointRepository.deleteAll();
    attendeeCountRepository.deleteAll();
    rsvpRepository.deleteAll();
    eventRepository.deleteAll();
    outboxEventRepository.deleteAll();
    domainEventRepository.deleteAll();
  }

  @Test
  void idempotentProjection_doesNotDoubleApplyEvents() {
    UUID eventId = UUID.randomUUID();
    UUID rsvpId = UUID.randomUUID();
    Instant now = Instant.now();

    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "EventCreated",
        now,
        new EventCreatedPayload(eventId, "Launch", now));
    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "EventCreated",
        now,
        new EventCreatedPayload(eventId, "Launch", now));

    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "RsvpCreated",
        now,
        new RsvpCreatedPayload(rsvpId, eventId, "Ada", now));
    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "RsvpCreated",
        now,
        new RsvpCreatedPayload(rsvpId, eventId, "Ada", now));

    projectionProcessor.catchUpNow();

    assertThat(eventRepository.count()).isEqualTo(1L);
    assertThat(rsvpRepository.count()).isEqualTo(1L);
    assertThat(attendeeCountRepository.findById(eventId).orElseThrow().getAttendeeCount())
        .isEqualTo(1L);
  }

  @Test
  void checkpointResume_doesNotReapplyOnSecondRun() {
    UUID eventId = UUID.randomUUID();
    Instant now = Instant.now();

    domainEventAppender.append(
        UUID.randomUUID(),
        "Event",
        eventId,
        "EventCreated",
        now,
        new EventCreatedPayload(eventId, "Summit", now));

    projectionProcessor.catchUpNow();
    long firstCount = eventRepository.count();
    long firstCheckpoint = checkpointRepository.findById("event-projections-v1").orElseThrow().getLastSeq();

    projectionProcessor.catchUpNow();
    long secondCount = eventRepository.count();
    long secondCheckpoint = checkpointRepository.findById("event-projections-v1").orElseThrow().getLastSeq();

    assertThat(firstCount).isEqualTo(1L);
    assertThat(secondCount).isEqualTo(1L);
    assertThat(secondCheckpoint).isEqualTo(firstCheckpoint);
  }
}
