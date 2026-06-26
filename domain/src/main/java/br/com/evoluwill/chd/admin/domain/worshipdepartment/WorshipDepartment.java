package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.ActivatableAggregateRoot;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;

public class WorshipDepartment extends ActivatableAggregateRoot<WorshipDepartmentID> {

    private static final String VALIDATION_FAILURE_MESSAGE = "Failed to create a Aggregate WorshipDepartment";

    private String name;

    private WorshipDepartment(
            final WorshipDepartmentID id,
            final String name,
            final boolean active,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        super(id, active, createdAt, updatedAt, deletedAt);
        this.name = name;
        selfValidate(VALIDATION_FAILURE_MESSAGE);
    }

    public static WorshipDepartment newWorshipDepartment(final String name, final boolean isActive) {
        final var id = WorshipDepartmentID.unique();
        final var now = InstantUtils.now();
        return new WorshipDepartment(id, name, isActive, now, now, initialDeletedAt(isActive, now));
    }

    public static WorshipDepartment with(final WorshipDepartment worshipDepartment) {
        return new WorshipDepartment(
                worshipDepartment.id,
                worshipDepartment.name,
                worshipDepartment.active,
                worshipDepartment.createdAt,
                worshipDepartment.updatedAt,
                worshipDepartment.deletedAt);
    }

    public static WorshipDepartment with(
            final WorshipDepartmentID id,
            final String name,
            final boolean isActive,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        return new WorshipDepartment(id, name, isActive, createdAt, updatedAt, deletedAt);
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new WorshipDepartmentValidator(this, handler).validate();
    }

    public WorshipDepartment update(final String name, final boolean isActive) {
        applyActivationState(isActive);
        this.name = name;
        selfValidate(VALIDATION_FAILURE_MESSAGE);
        return this;
    }

    public WorshipDepartment activate() {
        markActivated();
        return this;
    }

    public WorshipDepartment deactivate() {
        markDeactivated();
        return this;
    }

    public String getName() {
        return name;
    }
}
