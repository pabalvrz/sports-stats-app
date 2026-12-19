package com.pabalvrz.sportsstatsapp.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.pabalvrz.sportsstatsapp.domain.event.DomainEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportActivatedEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportCreatedEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportDeactivatedEvent;
import com.pabalvrz.sportsstatsapp.domain.event.sport.SportUpdatedEvent;
import com.pabalvrz.sportsstatsapp.domain.exception.SportNameRequiredException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SportDomainEventsTest {
    @Test
    void recordsOrderedImmutableStateAcrossTransitions() {
        Instant before = Instant.now();
        Sport original = Sport.create(" Football ");
        Sport renamed = original.rename(" Tennis ");
        Sport inactive = renamed.deactivate();
        Sport latest = inactive.activate();
        Instant after = Instant.now();

        assertThat(original.pullDomainEvents()).isEmpty();
        assertThat(renamed.pullDomainEvents()).isEmpty();
        assertThat(inactive.pullDomainEvents()).isEmpty();
        List<DomainEvent> events = latest.pullDomainEvents();
        assertThat(events).hasSize(4);
        assertThat(events.get(0)).isInstanceOf(SportCreatedEvent.class);
        assertThat(events.get(1)).isInstanceOf(SportUpdatedEvent.class);
        assertThat(events.get(2)).isInstanceOf(SportDeactivatedEvent.class);
        assertThat(events.get(3)).isInstanceOf(SportActivatedEvent.class);
        assertThat((SportCreatedEvent) events.get(0)).satisfies(e -> {
            assertThat(e.name()).isEqualTo("Football");
            assertThat(e.active()).isTrue();
        });
        assertThat((SportUpdatedEvent) events.get(1)).satisfies(e -> {
            assertThat(e.previousName()).isEqualTo("Football");
            assertThat(e.name()).isEqualTo("Tennis");
            assertThat(e.active()).isTrue();
        });
        assertThat((SportDeactivatedEvent) events.get(2)).satisfies(e -> {
            assertThat(e.name()).isEqualTo("Tennis");
            assertThat(e.active()).isFalse();
        });
        assertThat((SportActivatedEvent) events.get(3)).satisfies(e -> {
            assertThat(e.name()).isEqualTo("Tennis");
            assertThat(e.active()).isTrue();
        });
        assertThat(events).extracting(DomainEvent::eventId).doesNotHaveDuplicates().doesNotContainNull();
        assertThat(events).allSatisfy(e -> {
            assertThat(e.aggregateId()).isEqualTo(latest.getId());
            assertThat(e.occurredAt()).isBetween(before, after);
        });
        assertThatThrownBy(() -> events.clear()).isInstanceOf(UnsupportedOperationException.class);
        assertThat(latest.pullDomainEvents()).isEmpty();
    }

    @Test
    void noOpsAndInvalidTransitionsPreserveExistingEvents() {
        Sport sport = Sport.create("Tennis");
        assertThat(sport.rename(" Tennis ")).isSameAs(sport);
        assertThat(sport.activate()).isSameAs(sport);
        assertThatThrownBy(() -> sport.rename(" ")).isInstanceOf(SportNameRequiredException.class);
        assertThat(sport.pullDomainEvents()).hasSize(1).first().isInstanceOf(SportCreatedEvent.class);
        Sport inactive = Sport.reconstitute(UUID.randomUUID(), "Tennis", false);
        assertThat(inactive.deactivate()).isSameAs(inactive);
        assertThat(inactive.pullDomainEvents()).isEmpty();
        assertThatThrownBy(() -> Sport.create(null)).isInstanceOf(SportNameRequiredException.class);
    }

    @Test
    void reusingPreviousInstancesCreatesIndependentEventHistories() {
        Sport sport = Sport.create("Tennis");
        Sport renamed = sport.rename("Rugby");
        List<DomainEvent> before = renamed.pullDomainEvents();
        Sport next = sport.deactivate();
        assertThat(next.pullDomainEvents()).singleElement().isInstanceOf(SportDeactivatedEvent.class);
        Sport later = renamed.deactivate();
        assertThat(later.pullDomainEvents()).singleElement().isInstanceOf(SportDeactivatedEvent.class);
        assertThat(before).hasSize(2);
    }

    @Test
    void transferDoesNotRegenerateEarlierEvent() {
        Sport first = Sport.create("Tennis");
        Sport second = first.rename("Rugby");
        Sport third = second.deactivate();
        List<DomainEvent> events = third.pullDomainEvents();
        assertThat(events.get(0)).isInstanceOf(SportCreatedEvent.class);
        assertThat(events.get(0).eventId()).isNotNull();
        assertThat(events.get(0).occurredAt()).isNotNull();
        assertThat(first.pullDomainEvents()).isEmpty();
        assertThat(second.pullDomainEvents()).isEmpty();
    }
}
