package br.com.evoluwill.chd.admin.application.fixture;

import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceCommand;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;

public final class WorshipServiceCommandFixture {

    private WorshipServiceCommandFixture() {
    }

    public static CreateWorshipServiceCommand defaultCreateCommand() {
        return CreateWorshipServiceCommand.with(
                WorshipServiceFixture.DESCRIPTION,
                WorshipServiceFixture.DEFAULT_IS_ACTIVE);
    }

    public static CreateWorshipServiceCommand createCommand(final String description, final Boolean isActive) {
        return CreateWorshipServiceCommand.with(description, isActive);
    }

    public static UpdateWorshipServiceCommand defaultUpdateCommand(final WorshipServiceID id) {
        return UpdateWorshipServiceCommand.with(id.getValue(), WorshipServiceFixture.ALT_DESCRIPTION);
    }

    public static UpdateWorshipServiceCommand updateCommand(final String id, final String description) {
        return UpdateWorshipServiceCommand.with(id, description);
    }

    public static String fixedIdValue() {
        return TestIdsFixture.FIXED_ID;
    }

    public static String notFoundIdValue() {
        return TestIdsFixture.NOT_FOUND_ID;
    }
}
