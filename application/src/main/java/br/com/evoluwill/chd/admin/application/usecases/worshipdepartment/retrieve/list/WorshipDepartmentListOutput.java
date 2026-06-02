package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list;

import java.time.Instant;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;

public record WorshipDepartmentListOutput(
        String id,
        String name,
        boolean isActive,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt) {

    public static WorshipDepartmentListOutput from(final WorshipDepartment worshipDepartment) {
        return new WorshipDepartmentListOutput(
                worshipDepartment.getId().getValue(),
                worshipDepartment.getName(),
                worshipDepartment.isActive(),
                worshipDepartment.getCreatedAt(),
                worshipDepartment.getUpdatedAt(),
                worshipDepartment.getDeletedAt());
    }
}
