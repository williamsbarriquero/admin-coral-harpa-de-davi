package br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get;

import java.util.Objects;

import br.com.evoluwill.chd.admin.application.usecases.worshipservice.WorshipServiceOutput;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;

public class DefaultGetWorshipServiceByIdUseCase extends GetWorshipServiceByIdUseCase {

    private final WorshipServiceGateway worshipServiceGateway;

    public DefaultGetWorshipServiceByIdUseCase(final WorshipServiceGateway worshipServiceGateway) {
        this.worshipServiceGateway = Objects.requireNonNull(worshipServiceGateway);
    }

    @Override
    public WorshipServiceOutput execute(final String id) {
        final var worshipServiceId = WorshipServiceID.from(id);
        return this.worshipServiceGateway.findById(worshipServiceId)
                .filter(WorshipService::isActive)
                .map(WorshipServiceOutput::from)
                .orElseThrow(NotFoundException.supplier(WorshipService.class, worshipServiceId));
    }
}
