package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.presenters;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.WorshipDepartmentOutput;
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
}
