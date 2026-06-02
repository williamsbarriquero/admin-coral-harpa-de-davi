package br.com.evoluwill.chd.admin.application.usecases.member.update;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.exceptions.DomainException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.validation.Error;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class DefaultUpdateMemberUseCase extends UpdateMemberUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;
    private final MemberGateway memberGateway;

    public DefaultUpdateMemberUseCase(
            final WorshipDepartmentGateway worshipDepartmentGateway,
            final MemberGateway memberGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
        this.memberGateway = Objects.requireNonNull(memberGateway);
    }

    @Override
    public UpdateMemberOutput execute(final UpdateMemberCommand command) {
        final var id = MemberID.from(command.id());
        final var name = command.name();
        final var isActive = command.isActive();
        final var phone = command.phone();
        final var birthDate = command.birthDate();
        final var memberType = command.memberType();
        final var worshipDepartments = toWorshipDepartmentID(command.worshipDepartments());

        final var member = this.memberGateway.findById(id)
                .orElseThrow(notFound(id));

        final var notification = Notification.create();
        notification.append(validateWorshipDepartments(worshipDepartments));
        notification.validate(() -> member.update(name, phone, birthDate, isActive, memberType, worshipDepartments));

        if (notification.hasError()) {
            throw new NotificationException(
                    "Could not update Aggregate Member %s".formatted(command.id()), notification);
        }

        return UpdateMemberOutput.from(this.memberGateway.update(member));
    }

    private ValidationHandler validateWorshipDepartments(List<WorshipDepartmentID> ids) {
        final var notification = Notification.create();
        if (ids == null || ids.isEmpty()) {
            return notification;
        }

        final var retrievedIds = worshipDepartmentGateway.existsByIds(ids);

        if (ids.size() != retrievedIds.size()) {
            final var missingIds = new ArrayList<>(ids);
            missingIds.removeAll(retrievedIds);

            final var missingIdsMessage = missingIds.stream()
                    .map(WorshipDepartmentID::getValue)
                    .collect(Collectors.joining(", "));

            notification
                    .append(new Error("Some worship departments could not be found: %s".formatted(missingIdsMessage)));
        }

        return notification;
    }

    private Supplier<DomainException> notFound(final Identifier identifier) {
        return () -> NotFoundException.with(Member.class, identifier);
    }

    private List<WorshipDepartmentID> toWorshipDepartmentID(final List<String> worshipDepartments) {
        return worshipDepartments.stream()
                .map(WorshipDepartmentID::from)
                .toList();
    }
}
