package br.com.evoluwill.chd.admin.application.fixture;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentCommand;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public final class WorshipDepartmentCommandFixture {

    private WorshipDepartmentCommandFixture() {
    }

    public static CreateWorshipDepartmentCommand defaultCreateCommand() {
        return CreateWorshipDepartmentCommand.with(
                WorshipDepartmentFixture.NAME_LOUVOR,
                WorshipDepartmentFixture.DEFAULT_IS_ACTIVE);
    }

    public static CreateWorshipDepartmentCommand createCommand(final String name, final Boolean isActive) {
        return CreateWorshipDepartmentCommand.with(name, isActive);
    }

    public static UpdateWorshipDepartmentCommand defaultUpdateCommand(final WorshipDepartmentID id) {
        return UpdateWorshipDepartmentCommand.with(
                id.getValue(),
                WorshipDepartmentFixture.NAME,
                WorshipDepartmentFixture.DEFAULT_IS_ACTIVE);
    }

    public static UpdateWorshipDepartmentCommand updateCommand(
            final String id,
            final String name,
            final Boolean isActive) {
        return UpdateWorshipDepartmentCommand.with(id, name, isActive);
    }

    public static String fixedIdValue() {
        return TestIdsFixture.FIXED_ID;
    }

    public static String notFoundIdValue() {
        return TestIdsFixture.NOT_FOUND_ID;
    }
}
