package br.com.evoluwill.chd.admin.domain.worshipservice;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.ActivatableAggregateRoot;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;

public class WorshipService extends ActivatableAggregateRoot<WorshipServiceID> {

    private static final String VALIDATION_FAILURE_MESSAGE = "Failed to create a Aggregate WorshipService";

    private String description;

    private WorshipService(
            final WorshipServiceID id,
            final String description,
            final boolean active,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        super(id, active, createdAt, updatedAt, deletedAt);
        this.description = description;
        selfValidate(VALIDATION_FAILURE_MESSAGE);
    }

    public static WorshipService newWorshipService(final String description, final boolean isActive) {
        final var id = WorshipServiceID.unique();
        final var now = InstantUtils.now();
        return new WorshipService(id, description, isActive, now, now, initialDeletedAt(isActive, now));
    }

    public static WorshipService with(final WorshipService worshipService) {
        return new WorshipService(
                worshipService.id,
                worshipService.description,
                worshipService.active,
                worshipService.createdAt,
                worshipService.updatedAt,
                worshipService.deletedAt);
    }

    public static WorshipService with(
            final WorshipServiceID id,
            final String description,
            final boolean isActive,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        return new WorshipService(id, description, isActive, createdAt, updatedAt, deletedAt);
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new WorshipServiceValidator(this, handler).validate();
    }

    public WorshipService update(final String description) {
        this.description = description;
        touchUpdatedAt();
        selfValidate(VALIDATION_FAILURE_MESSAGE);
        return this;
    }

    public WorshipService activate() {
        markActivated();
        return this;
    }

    public WorshipService deactivate() {
        markDeactivated();
        return this;
    }

    public String getDescription() {
        return description;
    }
}
