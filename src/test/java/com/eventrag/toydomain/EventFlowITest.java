package com.eventrag.toydomain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.eventrag.toydomain.eventstore.DomainEventRepository;
import com.eventrag.toydomain.projections.EventProjectionProcessor;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class EventFlowITest {
  @LocalServerPort private int port;

  @Autowired private TestRestTemplate http;

  @Autowired private DomainEventRepository domainEventRepository;
  @Autowired private EventProjectionProcessor projectionProcessor;

  @Test
  void createEventAndRsvp_updatesProjections_andAppendsDomainEvents() {
    var createEventResp =
        http.postForEntity("http://localhost:" + port + "/events", new EventRequest("Launch", null), EventResponse.class);
    assertThat(createEventResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

    UUID eventId = createEventResp.getBody().id();

    await()
        .atMost(Duration.ofSeconds(5))
        .untilAsserted(
            () -> {
              projectionProcessor.catchUpNow();
              CountResponse eventCount =
                  http.getForObject("http://localhost:" + port + "/events/count", CountResponse.class);
              assertThat(eventCount.count()).isEqualTo(1L);
            });

    var createRsvpResp =
        http.postForEntity(
            "http://localhost:" + port + "/events/" + eventId + "/rsvps",
            new RsvpRequest("Ada"),
            RsvpResponse.class);
    assertThat(createRsvpResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

    await()
        .atMost(Duration.ofSeconds(5))
        .untilAsserted(
            () -> {
              projectionProcessor.catchUpNow();
              CountResponse attendeeCount =
                  http.getForObject(
                      "http://localhost:" + port + "/events/" + eventId + "/attendee-count", CountResponse.class);
              assertThat(attendeeCount.count()).isEqualTo(1L);
              assertThat(domainEventRepository.count()).isEqualTo(2L);
            });
  }

  record EventRequest(String name, String startsAt) {}

  record EventResponse(UUID id, String name, String startsAt) {}

  record RsvpRequest(String attendeeName) {}

  record RsvpResponse(UUID id, UUID eventId, String attendeeName, String createdAt) {}

  record CountResponse(Long count) {}
}
