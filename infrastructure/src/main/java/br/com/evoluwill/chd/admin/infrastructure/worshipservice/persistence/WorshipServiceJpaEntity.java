package br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "WorshipService")
@Table(name = "worship_services")
public class WorshipServiceJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "description", nullable = false)
    private String description;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP(6)")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP(6)")
    private Instant updatedAt;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP(6)")
    private Instant deletedAt;

    public WorshipServiceJpaEntity() {
    }

    private WorshipServiceJpaEntity(
            final String id,
            final String description,
            final boolean active,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        this.id = id;
        this.description = description;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static WorshipServiceJpaEntity from(final WorshipService worshipService) {
        return new WorshipServiceJpaEntity(
                worshipService.getId().getValue(),
                worshipService.getDescription(),
                worshipService.isActive(),
                worshipService.getCreatedAt(),
                worshipService.getUpdatedAt(),
                worshipService.getDeletedAt());
    }

    public WorshipService toAggregate() {
        return WorshipService.with(
                WorshipServiceID.from(getId()),
                getDescription(),
                isActive(),
                getCreatedAt(),
                getUpdatedAt(),
                getDeletedAt());
    }

    public String getId() {
        return id;
    }

    public WorshipServiceJpaEntity setId(final String id) {
        this.id = id;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public WorshipServiceJpaEntity setDescription(final String description) {
        this.description = description;
        return this;
    }

    public boolean isActive() {
        return active;
    }

    public WorshipServiceJpaEntity setActive(final boolean active) {
        this.active = active;
        return this;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public WorshipServiceJpaEntity setCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public WorshipServiceJpaEntity setUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public WorshipServiceJpaEntity setDeletedAt(final Instant deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }
}
