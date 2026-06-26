package br.com.evoluwill.chd.admin.infrastructure.config.usecases;

import java.util.Objects;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.DefaultCreateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete.DefaultDeleteWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete.DeleteWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get.DefaultGetWorshipServiceByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get.GetWorshipServiceByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list.DefaultListWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list.ListWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.DefaultUpdateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

@Configuration
public class WorshipServiceUseCasesConfig {

    private final WorshipServiceGateway worshipServiceGateway;

    public WorshipServiceUseCasesConfig(final WorshipServiceGateway worshipServiceGateway) {
        this.worshipServiceGateway = Objects.requireNonNull(worshipServiceGateway);
    }

    @Bean
    protected CreateWorshipServiceUseCase createWorshipServiceUseCase() {
        return new DefaultCreateWorshipServiceUseCase(this.worshipServiceGateway);
    }

    @Bean
    protected UpdateWorshipServiceUseCase updateWorshipServiceUseCase() {
        return new DefaultUpdateWorshipServiceUseCase(this.worshipServiceGateway);
    }

    @Bean
    protected DeleteWorshipServiceUseCase deleteWorshipServiceUseCase() {
        return new DefaultDeleteWorshipServiceUseCase(this.worshipServiceGateway);
    }

    @Bean
    protected GetWorshipServiceByIdUseCase getWorshipServiceByIdUseCase() {
        return new DefaultGetWorshipServiceByIdUseCase(this.worshipServiceGateway);
    }

    @Bean
    protected ListWorshipServiceUseCase listWorshipServiceUseCase() {
        return new DefaultListWorshipServiceUseCase(this.worshipServiceGateway);
    }
}
