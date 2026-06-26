package br.com.evoluwill.chd.admin.application.usecases.worshipservice.create;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

public class DefaultCreateWorshipServiceUseCase extends CreateWorshipServiceUseCase {

    private final WorshipServiceGateway worshipServiceGateway;

    public DefaultCreateWorshipServiceUseCase(final WorshipServiceGateway worshipServiceGateway) {
        this.worshipServiceGateway = Objects.requireNonNull(worshipServiceGateway);
    }

    @Override
    public CreateWorshipServiceOutput execute(final CreateWorshipServiceCommand command) {
        final var description = command.description();
        final var isActive = command.isActive();

        final var notification = Notification.create();
        final var worshipService = notification
                .validate(() -> WorshipService.newWorshipService(description, isActive));

        if (notification.hasError()) {
            throw new NotificationException("Could not create Aggregate WorshipService", notification);
        }

        return CreateWorshipServiceOutput.from(this.worshipServiceGateway.create(worshipService));
    }
}
