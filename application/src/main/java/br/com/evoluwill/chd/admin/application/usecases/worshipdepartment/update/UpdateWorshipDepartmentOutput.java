package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;

public record UpdateWorshipDepartmentOutput(String id) {

    public static UpdateWorshipDepartmentOutput from(final WorshipDepartment worshipDepartment) {
        return new UpdateWorshipDepartmentOutput(worshipDepartment.getId().getValue());
    }
}
