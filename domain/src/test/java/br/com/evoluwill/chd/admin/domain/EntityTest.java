package br.com.evoluwill.chd.admin.domain;

import java.io.Serial;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.evoluwill.chd.admin.domain.event.DomainEvent;
import br.com.evoluwill.chd.admin.domain.utils.IdUtils;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;

public class EntityTest extends UnitTest {

    @Test
    @DisplayName("Given null as events, when instantiate, should be ok")
    void testGivenNullAsEventsWhenInstantiateShouldBeOk() {

        // given
        final List<DomainEvent> events = null;

        // when
        final var anEntity = new DummyEntity(new DummyID(), events);

        // then
        Assertions.assertNotNull(anEntity.getDomainEvents());
        Assertions.assertTrue(anEntity.getDomainEvents().isEmpty());
    }

    @Test
    @DisplayName("Given domain events, when pass in constructor, should create a defensive clone")
    void testGivenDomainEventsWhenPassInConstructorShouldCreateADefensiveClone() {

        // given
        final List<DomainEvent> events = new ArrayList<>();
        events.add((DomainEvent) InstantUtils::now);

        // when
        final var anEntity = new DummyEntity(new DummyID(), events);

        // then
        Assertions.assertNotNull(anEntity.getDomainEvents());
        Assertions.assertEquals(1, anEntity.getDomainEvents().size());

        final var actualException = Assertions.assertThrows(UnsupportedOperationException.class, () -> {
            final var actualEvents = anEntity.getDomainEvents();
            actualEvents.add((DomainEvent) InstantUtils::now);
        });

        Assertions.assertNotNull(actualException);
    }

    @Test
    @DisplayName("Given empty domain events, when calls register event, should add event to list")
    void testGivenEmptyDomainEventsWhenCallsRegisterEventShouldAddEventToList() {

        // given
        final var expectedEvents = 1;
        final var anEntity = new DummyEntity(new DummyID(), new ArrayList<>());

        // when
        anEntity.registerEvent(new DummyEvent());

        // then
        Assertions.assertNotNull(anEntity.getDomainEvents());
        Assertions.assertEquals(expectedEvents, anEntity.getDomainEvents().size());
    }

    @Test
    @DisplayName("Given a few domain events, when calls publish events, should call publisher and clear the list")
    void testGivenAFewDomainEventsWhenCallsPublishEventsShouldCallPublisherAndClearTheList() {

        // given
        final var expectedEvents = 0;
        final var expectedSentEvents = 2;
        final var counter = new AtomicInteger(0);
        final var anEntity = new DummyEntity(new DummyID(), new ArrayList<>());

        anEntity.registerEvent(new DummyEvent());
        anEntity.registerEvent(new DummyEvent());

        Assertions.assertEquals(2, anEntity.getDomainEvents().size());

        // when
        anEntity.publishDomainEvents(event -> counter.incrementAndGet());

        // then
        Assertions.assertNotNull(anEntity.getDomainEvents());
        Assertions.assertEquals(expectedEvents, anEntity.getDomainEvents().size());
        Assertions.assertEquals(expectedSentEvents, counter.get());
    }

    public static class DummyEvent implements DomainEvent {

        @Serial
        private static final long serialVersionUID = -5455070201880064341L;

        @Override
        public Instant occurredOn() {
            return InstantUtils.now();
        }
    }

    public static class DummyID extends Identifier {

        private final String id;

        public DummyID() {
            this.id = IdUtils.uuid();
        }

        @Override
        public String getValue() {
            return this.id;
        }
    }

    public static class DummyEntity extends Entity<DummyID> {

        public DummyEntity(DummyID dummyID, List<DomainEvent> domainEvents) {
            super(dummyID, domainEvents);
        }

        @Override
        public void validate(ValidationHandler handler) {
            // Do nothing
        }
    }
}
