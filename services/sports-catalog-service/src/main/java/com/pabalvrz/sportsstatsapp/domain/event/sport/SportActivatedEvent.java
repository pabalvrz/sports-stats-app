package com.pabalvrz.sportsstatsapp.domain.event.sport;

import com.pabalvrz.sportsstatsapp.domain.event.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record SportActivatedEvent(UUID eventId, UUID aggregateId, Instant occurredAt,
        String name, boolean active) implements DomainEvent {
}
