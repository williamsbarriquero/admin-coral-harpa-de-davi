package br.com.evoluwill.chd.admin.application.usecases.member.create;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.validation.Error;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class DefaultCreateMemberUseCase extends CreateMemberUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;
    private final MemberGateway memberGateway;

    public DefaultCreateMemberUseCase(
            final WorshipDepartmentGateway worshipDepartmentGateway,
            final MemberGateway memberGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
        this.memberGateway = Objects.requireNonNull(memberGateway);
    }

    @Override
    public CreateMemberOutput execute(final CreateMemberCommand command) {
        final var name = command.name();
        final var isActive = command.isActive();
        final var phone = command.phone();
        final var birthDate = command.birthDate();
        final var memberType = command.memberType();
        final var worshipDepartments = toWorshipDepartmentID(command.worshipDepartments());

        final var notification = Notification.create();
        notification.append(validateWorshipDepartments(worshipDepartments));

        final var aMember = notification
                .validate(() -> Member.newMember(name, phone, birthDate, isActive, memberType));

        if (notification.hasError()) {
            throw new NotificationException("Could not create Aggregate Member", notification);
        }

        aMember.addWorshipDepartments(worshipDepartments);

        return CreateMemberOutput.from(this.memberGateway.create(aMember));
    }

    private ValidationHandler validateWorshipDepartments(final List<WorshipDepartmentID> ids) {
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

            notification.append(new Error(
                    "Some categories could not be found: %s".formatted(missingIdsMessage)));
        }

        return notification;
    }

    private List<WorshipDepartmentID> toWorshipDepartmentID(final List<String> worshipDepartments) {
        return worshipDepartments.stream()
                .map(WorshipDepartmentID::from)
                .toList();
    }
}
