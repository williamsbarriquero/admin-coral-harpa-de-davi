package br.com.evoluwill.chd.admin.application.usecases.worshipservice.update;

import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;

public record UpdateWorshipServiceOutput(String id) {

    public static UpdateWorshipServiceOutput from(final WorshipService worshipService) {
        return new UpdateWorshipServiceOutput(worshipService.getId().getValue());
    }
}
