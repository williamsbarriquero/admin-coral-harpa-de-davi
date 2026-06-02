package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class DefaultDeleteWorshipDepartmentUseCase extends DeleteWorshipDepartmentUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;

    public DefaultDeleteWorshipDepartmentUseCase(final WorshipDepartmentGateway worshipDepartmentGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
    }

    @Override
    public void execute(final String id) {
        this.worshipDepartmentGateway.deleteById(WorshipDepartmentID.from(id));
    }
}
