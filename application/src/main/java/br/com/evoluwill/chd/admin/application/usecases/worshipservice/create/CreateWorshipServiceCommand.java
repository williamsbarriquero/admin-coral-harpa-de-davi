package br.com.evoluwill.chd.admin.application.usecases.worshipservice.create;

public record CreateWorshipServiceCommand(
        String description,
        boolean isActive) {

    public static CreateWorshipServiceCommand with(
            final String description,
            final Boolean isActive) {
        return new CreateWorshipServiceCommand(
                description,
                isActive != null ? isActive : true);
    }
}
