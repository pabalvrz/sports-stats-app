package com.pabalvrz.sportsstatsapp.domain.aggregate;

import static org.assertj.core.api.Assertions.assertThat;

import com.pabalvrz.sportsstatsapp.domain.event.sport.SportCreatedEvent;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AggregateRootTest {
    @Test
    void transferMovesTheSameEventWithoutChangingItsIdentityOrTimestamp() {
        var event = new SportCreatedEvent(UUID.randomUUID(), UUID.randomUUID(), Instant.now(), "Tennis", true);
        var source = new TestAggregate();
        var target = new TestAggregate();
        source.registerEvent(event);
        source.transferEventsTo(target);
        assertThat(source.pullDomainEvents()).isEmpty();
        assertThat(target.pullDomainEvents()).singleElement().isSameAs(event);
        assertThat(target.pullDomainEvents()).isEmpty();
    }

    private static class TestAggregate extends AggregateRoot {
    }
}
