package com.pabalvrz.sportsstatsapp.domain.aggregate;

import com.pabalvrz.sportsstatsapp.domain.event.DomainEvent;

import java.util.ArrayList;
import java.util.List;

public abstract class AggregateRoot {
    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected final void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    protected final void transferEventsTo(AggregateRoot successor) {
        successor.domainEvents.addAll(domainEvents);
        domainEvents.clear();
    }

    public final List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = List.copyOf(domainEvents);
        domainEvents.clear();
        return events;
    }
}
