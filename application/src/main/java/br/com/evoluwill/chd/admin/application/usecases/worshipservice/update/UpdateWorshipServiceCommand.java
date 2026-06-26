package br.com.evoluwill.chd.admin.application.usecases.worshipservice.update;

public record UpdateWorshipServiceCommand(
        String id,
        String description) {

    public static UpdateWorshipServiceCommand with(
            final String id,
            final String description) {
        return new UpdateWorshipServiceCommand(id, description);
    }
}
