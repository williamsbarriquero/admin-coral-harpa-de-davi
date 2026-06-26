package br.com.evoluwill.chd.admin.application.usecases.worshipservice.update;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;

public class DefaultUpdateWorshipServiceUseCase extends UpdateWorshipServiceUseCase {

    private final WorshipServiceGateway worshipServiceGateway;

    public DefaultUpdateWorshipServiceUseCase(final WorshipServiceGateway worshipServiceGateway) {
        this.worshipServiceGateway = Objects.requireNonNull(worshipServiceGateway);
    }

    @Override
    public UpdateWorshipServiceOutput execute(final UpdateWorshipServiceCommand command) {
        final var id = WorshipServiceID.from(command.id());
        final var description = command.description();

        final var worshipService = this.worshipServiceGateway.findById(id)
                .filter(WorshipService::isActive)
                .map(WorshipService::with)
                .orElseThrow(NotFoundException.supplier(WorshipService.class, id));

        final var notification = Notification.create();
        notification.validate(() -> worshipService.update(description));

        if (notification.hasError()) {
            throw new NotificationException(
                    "Could not update Aggregate WorshipService %s".formatted(command.id()), notification);
        }

        return UpdateWorshipServiceOutput.from(this.worshipServiceGateway.update(worshipService));
    }
}
