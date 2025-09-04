package com.eventrag.toydomain.contracts;

import java.time.Instant;
import java.util.UUID;

public record RsvpCreatedPayload(UUID rsvpId, UUID eventId, String attendeeName, Instant createdAt) {}
