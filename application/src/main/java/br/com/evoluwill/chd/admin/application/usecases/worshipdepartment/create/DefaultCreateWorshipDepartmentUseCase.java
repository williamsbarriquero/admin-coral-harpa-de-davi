package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;

public class DefaultCreateWorshipDepartmentUseCase extends CreateWorshipDepartmentUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;

    public DefaultCreateWorshipDepartmentUseCase(final WorshipDepartmentGateway worshipDepartmentGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
    }

    @Override
    public CreateWorshipDepartmentOutput execute(final CreateWorshipDepartmentCommand command) {
        final var name = command.name();
        final var isActive = command.isActive();

        final var notification = Notification.create();
        final var worshipDepartment = notification
                .validate(() -> WorshipDepartment.newWorshipDepartment(name, isActive));

        if (notification.hasError()) {
            throw new NotificationException("Could not create Aggregate WorshipDepartment", notification);
        }

        return CreateWorshipDepartmentOutput.from(this.worshipDepartmentGateway.create(worshipDepartment));
    }
}
