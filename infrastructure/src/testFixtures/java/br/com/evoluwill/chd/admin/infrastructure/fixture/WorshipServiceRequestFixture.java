package br.com.evoluwill.chd.admin.infrastructure.fixture;

import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.CreateWorshipServiceRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.UpdateWorshipServiceRequest;

public final class WorshipServiceRequestFixture {

    private WorshipServiceRequestFixture() {
    }

    public static CreateWorshipServiceRequest defaultCreateRequest() {
        return new CreateWorshipServiceRequest(
                WorshipServiceFixture.DESCRIPTION,
                WorshipServiceFixture.DEFAULT_IS_ACTIVE);
    }

    public static CreateWorshipServiceRequest createRequest(final String description, final Boolean active) {
        return new CreateWorshipServiceRequest(description, active);
    }

    public static UpdateWorshipServiceRequest defaultUpdateRequest() {
        return new UpdateWorshipServiceRequest(WorshipServiceFixture.ALT_DESCRIPTION);
    }

    public static String fixedIdValue() {
        return TestIdsFixture.FIXED_ID;
    }
}
