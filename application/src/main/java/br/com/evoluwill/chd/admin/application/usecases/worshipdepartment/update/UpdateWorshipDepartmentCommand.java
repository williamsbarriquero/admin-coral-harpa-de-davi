package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update;

public record UpdateWorshipDepartmentCommand(
        String id,
        String name,
        boolean isActive) {

    public static UpdateWorshipDepartmentCommand with(
            final String id,
            final String name,
            final Boolean isActive) {
        return new UpdateWorshipDepartmentCommand(
                id,
                name,
                isActive != null ? isActive : true);
    }
}
