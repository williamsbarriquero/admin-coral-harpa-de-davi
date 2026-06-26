package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list;

import java.util.List;
import java.util.Objects;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;

public class DefaultListWorshipDepartmentUseCase extends ListWorshipDepartmentUseCase {

    private final WorshipDepartmentGateway worshipDepartmentGateway;

    public DefaultListWorshipDepartmentUseCase(final WorshipDepartmentGateway worshipDepartmentGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
    }

    @Override
    public List<WorshipDepartmentOutput> execute(final Void unused) {
        return this.worshipDepartmentGateway.findAll().stream()
                .map(WorshipDepartmentOutput::from)
                .toList();
    }
}
