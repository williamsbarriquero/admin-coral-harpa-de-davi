package br.com.evoluwill.chd.admin.infrastructure.worshipservice.presenters;

import br.com.evoluwill.chd.admin.application.usecases.worshipservice.WorshipServiceOutput;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.WorshipServiceResponse;

public interface WorshipServiceApiPresenter {

    static WorshipServiceResponse present(final WorshipServiceOutput output) {
        return new WorshipServiceResponse(
                output.id(),
                output.description(),
                output.active(),
                output.createdAt(),
                output.updatedAt(),
                output.deletedAt());
    }
}
