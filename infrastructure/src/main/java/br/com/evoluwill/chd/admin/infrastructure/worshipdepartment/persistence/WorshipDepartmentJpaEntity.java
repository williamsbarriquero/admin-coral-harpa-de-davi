package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "WorshipDepartment")
@Table(name = "worship_departments")
public class WorshipDepartmentJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP(6)")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP(6)")
    private Instant updatedAt;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP(6)")
    private Instant deletedAt;

    public WorshipDepartmentJpaEntity() {
    }

    private WorshipDepartmentJpaEntity(
            final String id,
            final String name,
            final boolean active,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        this.id = id;
        this.name = name;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static WorshipDepartmentJpaEntity from(final WorshipDepartment worshipDepartment) {
        return new WorshipDepartmentJpaEntity(
                worshipDepartment.getId().getValue(),
                worshipDepartment.getName(),
                worshipDepartment.isActive(),
                worshipDepartment.getCreatedAt(),
                worshipDepartment.getUpdatedAt(),
                worshipDepartment.getDeletedAt());
    }

    public WorshipDepartment toAggregate() {
        return WorshipDepartment.with(
                WorshipDepartmentID.from(getId()),
                getName(),
                isActive(),
                getCreatedAt(),
                getUpdatedAt(),
                getDeletedAt());
    }

    public String getId() {
        return id;
    }

    public WorshipDepartmentJpaEntity setId(final String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public WorshipDepartmentJpaEntity setName(final String name) {
        this.name = name;
        return this;
    }

    public boolean isActive() {
        return active;
    }

    public WorshipDepartmentJpaEntity setActive(final boolean active) {
        this.active = active;
        return this;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public WorshipDepartmentJpaEntity setCreatedAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public WorshipDepartmentJpaEntity setUpdatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public WorshipDepartmentJpaEntity setDeletedAt(final Instant deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }
}
