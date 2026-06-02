package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;

public record WorshipDepartmentOutput(
        String id,
        String name,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt) {

    public static WorshipDepartmentOutput from(final WorshipDepartment worshipDepartment) {
        return new WorshipDepartmentOutput(
                worshipDepartment.getId().getValue(),
                worshipDepartment.getName(),
                worshipDepartment.isActive(),
                worshipDepartment.getCreatedAt(),
                worshipDepartment.getUpdatedAt(),
                worshipDepartment.getDeletedAt());
    }
}
