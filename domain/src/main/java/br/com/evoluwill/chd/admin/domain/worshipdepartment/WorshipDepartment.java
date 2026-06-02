package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.AggregateRoot;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;

public class WorshipDepartment extends AggregateRoot<WorshipDepartmentID> {

    private String name;
    private boolean active;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    private WorshipDepartment(
            final WorshipDepartmentID id,
            final String name, final boolean active,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        super(id);
        this.name = name;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
        selfValidate();
    }

    public static WorshipDepartment newWorshipDepartment(final String name, final boolean isActive) {
        final var id = WorshipDepartmentID.unique();
        final var now = InstantUtils.now();
        final var deletedAt = isActive ? null : now;
        return new WorshipDepartment(id, name, isActive, now, now, deletedAt);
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
        if (isActive) {
            activate();
        } else {
            deactivate();
        }
        this.name = name;
        selfValidate();
        return this;
    }

    public WorshipDepartment activate() {
        this.deletedAt = null;
        this.active = true;
        this.updatedAt = InstantUtils.now();
        return this;
    }

    public WorshipDepartment deactivate() {
        if (getDeletedAt() == null) {
            this.deletedAt = InstantUtils.now();
        }
        this.active = false;
        this.updatedAt = InstantUtils.now();
        return this;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    private void selfValidate() {
        final var notification = Notification.create();
        validate(notification);

        if (notification.hasError()) {
            throw new NotificationException("Failed to create a Aggregate WorshipDepartment", notification);
        }
    }
}
