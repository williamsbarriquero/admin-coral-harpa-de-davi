package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.presenters;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.WorshipDepartmentListOutput;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.WorshipDepartmentListResponse;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.WorshipDepartmentResponse;

public interface WorshipDepartmentApiPresenter {

    static WorshipDepartmentResponse present(final WorshipDepartmentOutput output) {
        return new WorshipDepartmentResponse(
                output.id(),
                output.name(),
                output.isActive(),
                output.createdAt(),
                output.updatedAt(),
                output.deletedAt());
    }

    static WorshipDepartmentListResponse present(final WorshipDepartmentListOutput output) {
        return new WorshipDepartmentListResponse(
                output.id(),
                output.name(),
                output.isActive(),
                output.createdAt(),
                output.updatedAt(),
                output.deletedAt());
    }
}
