package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;

public record CreateWorshipDepartmentOutput(String id) {

    public static CreateWorshipDepartmentOutput from(final String id) {
        return new CreateWorshipDepartmentOutput(id);
    }

    public static CreateWorshipDepartmentOutput from(final WorshipDepartment worshipDepartment) {
        return new CreateWorshipDepartmentOutput(worshipDepartment.getId().getValue());
    }
}
