package br.com.evoluwill.chd.admin.infrastructure.fixture;

import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.CreateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.UpdateWorshipDepartmentRequest;

public final class WorshipDepartmentRequestFixture {

    private WorshipDepartmentRequestFixture() {
    }

    public static CreateWorshipDepartmentRequest defaultCreateRequest() {
        return new CreateWorshipDepartmentRequest(
                WorshipDepartmentFixture.NAME,
                WorshipDepartmentFixture.DEFAULT_IS_ACTIVE);
    }

    public static CreateWorshipDepartmentRequest createRequest(final String name, final Boolean active) {
        return new CreateWorshipDepartmentRequest(name, active);
    }

    public static UpdateWorshipDepartmentRequest defaultUpdateRequest() {
        return new UpdateWorshipDepartmentRequest(
                WorshipDepartmentFixture.NAME,
                WorshipDepartmentFixture.DEFAULT_IS_ACTIVE);
    }

    public static String fixedIdValue() {
        return TestIdsFixture.FIXED_ID;
    }
}
