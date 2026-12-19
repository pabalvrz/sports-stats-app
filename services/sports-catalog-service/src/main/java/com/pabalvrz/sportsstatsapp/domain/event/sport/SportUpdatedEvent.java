package com.pabalvrz.sportsstatsapp.domain.event.sport;

import com.pabalvrz.sportsstatsapp.domain.event.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record SportUpdatedEvent(UUID eventId, UUID aggregateId, Instant occurredAt,
        String previousName, String name, boolean active) implements DomainEvent {
}
