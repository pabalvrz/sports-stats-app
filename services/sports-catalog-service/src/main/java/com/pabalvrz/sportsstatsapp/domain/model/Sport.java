package com.pabalvrz.sportsstatsapp.domain.model;

import com.pabalvrz.sportsstatsapp.domain.aggregate.AggregateRoot;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportActivatedEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportCreatedEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportDeactivatedEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportUpdatedEvent;
import com.pabalvrz.sportsstatsapp.domain.exception.SportIdentifierRequiredException;
import com.pabalvrz.sportsstatsapp.domain.exception.SportNameRequiredException;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;

@Getter
public final class Sport extends AggregateRoot {
    private final UUID id;
    private final String name;
    private final boolean active;

    private Sport(UUID id, String name, boolean active) {
        if (id == null) {
            throw new SportIdentifierRequiredException();
        }
        this.id = id;
        this.name = requireName(name);
        this.active = active;
    }

    public static Sport create(String name) {
        Sport sport = new Sport(UUID.randomUUID(), name, true);
        sport.registerEvent(new SportCreatedEvent(UUID.randomUUID(), sport.id, Instant.now(), sport.name, sport.active));
        return sport;
    }

    public static Sport reconstitute(UUID id, String name, boolean active) {
        return new Sport(id, name, active);
    }

    public Sport rename(String name) {
        String normalized = requireName(name);
        if (this.name.equals(normalized)) {
            return this;
        }
        Sport next = new Sport(id, normalized, active);
        transferEventsTo(next);
        next.registerEvent(new SportUpdatedEvent(UUID.randomUUID(), id, Instant.now(), this.name, next.name, next.active));
        return next;
    }

    public Sport activate() {
        if (active) {
            return this;
        }
        Sport next = new Sport(id, name, true);
        transferEventsTo(next);
        next.registerEvent(new SportActivatedEvent(UUID.randomUUID(), id, Instant.now(), next.name, next.active));
        return next;
    }

    public Sport deactivate() {
        if (!active) {
            return this;
        }
        Sport next = new Sport(id, name, false);
        transferEventsTo(next);
        next.registerEvent(new SportDeactivatedEvent(UUID.randomUUID(), id, Instant.now(), next.name, next.active));
        return next;
    }

    private static String requireName(String value) {
        if (value == null || value.isBlank()) {
            throw new SportNameRequiredException();
        }
        return value.trim();
    }
}
