package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create;

public record CreateWorshipDepartmentCommand(
        String name,
        boolean isActive) {

    public static CreateWorshipDepartmentCommand with(
            final String name,
            final Boolean isActive) {
        return new CreateWorshipDepartmentCommand(
                name,
                isActive != null ? isActive : true);
    }
}
