package com.eventrag.toydomain.contracts;

import java.time.Instant;
import java.util.UUID;

public record EventCreatedPayload(UUID eventId, String name, Instant startsAt) {}
