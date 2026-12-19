package com.pabalvrz.sportsstatsapp.domain.event;


import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {
    UUID eventId();
    UUID aggregateId();
    Instant occurredAt();
}
