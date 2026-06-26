package br.com.evoluwill.chd.admin.domain;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;

public abstract class ActivatableAggregateRoot<ID extends Identifier> extends AggregateRoot<ID> {

    protected boolean active;
    protected final Instant createdAt;
    protected Instant updatedAt;
    protected Instant deletedAt;

    protected ActivatableAggregateRoot(
            final ID id,
            final boolean active,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        super(id);
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    protected static Instant initialDeletedAt(final boolean isActive, final Instant now) {
        return isActive ? null : now;
    }

    protected void applyActivationState(final boolean isActive) {
        if (isActive) {
            markActivated();
        } else {
            markDeactivated();
        }
    }

    protected void markActivated() {
        this.deletedAt = null;
        this.active = true;
        this.updatedAt = InstantUtils.now();
    }

    protected void markDeactivated() {
        if (this.deletedAt == null) {
            this.deletedAt = InstantUtils.now();
        }
        this.active = false;
        this.updatedAt = InstantUtils.now();
    }

    protected void touchUpdatedAt() {
        this.updatedAt = InstantUtils.now();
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
}
