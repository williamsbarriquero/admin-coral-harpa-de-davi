package br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;

public class DefaultDeleteWorshipServiceUseCase extends DeleteWorshipServiceUseCase {

    private final WorshipServiceGateway worshipServiceGateway;

    public DefaultDeleteWorshipServiceUseCase(final WorshipServiceGateway worshipServiceGateway) {
        this.worshipServiceGateway = Objects.requireNonNull(worshipServiceGateway);
    }

    @Override
    public void execute(final String id) {
        this.worshipServiceGateway.findById(WorshipServiceID.from(id))
                .filter(WorshipService::isActive)
                .ifPresent(worshipService -> this.worshipServiceGateway.update(
                        WorshipService.with(worshipService).deactivate()));
    }
}
