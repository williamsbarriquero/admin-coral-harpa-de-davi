package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update;

import java.util.Objects;
import java.util.function.Supplier;

import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.exceptions.DomainException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class DefaultUpdateWorshipDepartmentUseCase extends UpdateWorshipDepartmentUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;

    public DefaultUpdateWorshipDepartmentUseCase(final WorshipDepartmentGateway worshipDepartmentGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
    }

    @Override
    public UpdateWorshipDepartmentOutput execute(final UpdateWorshipDepartmentCommand command) {
        final var id = WorshipDepartmentID.from(command.id());
        final var name = command.name();
        final var isActive = command.isActive();

        final var worshipDepartment = this.worshipDepartmentGateway.findById(id)
                .orElseThrow(notFound(id));

        final var notification = Notification.create();
        notification.validate(() -> worshipDepartment.update(name, isActive));

        if (notification.hasError()) {
            throw new NotificationException(
                    "Could not update Aggregate WorshipDepartment %s".formatted(command.id()), notification);
        }

        return UpdateWorshipDepartmentOutput.from(this.worshipDepartmentGateway.update(worshipDepartment));
    }

    private Supplier<DomainException> notFound(final Identifier identifier) {
        return () -> NotFoundException.with(WorshipDepartment.class, identifier);
    }
}
