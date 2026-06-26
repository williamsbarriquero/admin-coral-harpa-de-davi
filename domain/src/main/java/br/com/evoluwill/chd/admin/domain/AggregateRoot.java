package br.com.evoluwill.chd.admin.domain;

import java.util.Collections;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.event.DomainEvent;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;

public abstract class AggregateRoot<ID extends Identifier> extends Entity<ID> {

    protected AggregateRoot(final ID id) {
        this(id, Collections.emptyList());
    }

    protected AggregateRoot(final ID id, final List<DomainEvent> domainEvents) {
        super(id, domainEvents);
    }

    protected void selfValidate(final String failureMessage) {
        final var notification = Notification.create();
        validate(notification);

        if (notification.hasError()) {
            throw new NotificationException(failureMessage, notification);
        }
    }
}
