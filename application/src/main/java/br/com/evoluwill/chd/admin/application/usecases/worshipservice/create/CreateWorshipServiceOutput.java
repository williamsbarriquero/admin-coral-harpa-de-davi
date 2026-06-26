package br.com.evoluwill.chd.admin.application.usecases.worshipservice.create;

import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;

public record CreateWorshipServiceOutput(String id) {

    public static CreateWorshipServiceOutput from(final String id) {
        return new CreateWorshipServiceOutput(id);
    }

    public static CreateWorshipServiceOutput from(final WorshipService worshipService) {
        return new CreateWorshipServiceOutput(worshipService.getId().getValue());
    }
}
