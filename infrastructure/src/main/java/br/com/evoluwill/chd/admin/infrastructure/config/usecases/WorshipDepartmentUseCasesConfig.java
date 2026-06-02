package br.com.evoluwill.chd.admin.infrastructure.config.usecases;

import java.util.Objects;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.DefaultCreateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DefaultDeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.DefaultGetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.GetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.DefaultListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.ListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.DefaultUpdateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;

@Configuration
public class WorshipDepartmentUseCasesConfig {

    private final WorshipDepartmentGateway worshipDepartmentGateway;

    public WorshipDepartmentUseCasesConfig(final WorshipDepartmentGateway worshipDepartmentGateway) {
        this.worshipDepartmentGateway = Objects.requireNonNull(worshipDepartmentGateway);
    }

    @Bean
    protected CreateWorshipDepartmentUseCase createWorshipDepartmentUseCase() {
        return new DefaultCreateWorshipDepartmentUseCase(this.worshipDepartmentGateway);
    }

    @Bean
    protected UpdateWorshipDepartmentUseCase updateWorshipDepartmentUseCase() {
        return new DefaultUpdateWorshipDepartmentUseCase(this.worshipDepartmentGateway);
    }

    @Bean
    protected DeleteWorshipDepartmentUseCase deleteWorshipDepartmentUseCase() {
        return new DefaultDeleteWorshipDepartmentUseCase(this.worshipDepartmentGateway);
    }

    @Bean
    protected GetWorshipDepartmentByIdUseCase getWorshipDepartmentByIdUseCase() {
        return new DefaultGetWorshipDepartmentByIdUseCase(this.worshipDepartmentGateway);
    }

    @Bean
    protected ListWorshipDepartmentUseCase listWorshipDepartmentUseCase() {
        return new DefaultListWorshipDepartmentUseCase(this.worshipDepartmentGateway);
    }
}
