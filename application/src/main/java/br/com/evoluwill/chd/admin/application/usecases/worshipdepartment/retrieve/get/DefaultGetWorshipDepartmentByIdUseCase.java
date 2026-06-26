package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get;

import java.util.Objects;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class DefaultGetWorshipDepartmentByIdUseCase extends GetWorshipDepartmentByIdUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;

    public DefaultGetWorshipDepartmentByIdUseCase(final WorshipDepartmentGateway worshipDepartmentGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
    }

    @Override
    public WorshipDepartmentOutput execute(final String id) {
        final var worshipDepartmentId = WorshipDepartmentID.from(id);
        return this.worshipDepartmentGateway.findById(worshipDepartmentId)
                .map(WorshipDepartmentOutput::from)
                .orElseThrow(NotFoundException.supplier(WorshipDepartment.class, worshipDepartmentId));
    }
}
