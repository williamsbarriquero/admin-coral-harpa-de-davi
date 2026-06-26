package br.com.evoluwill.chd.admin.domain.fixture;

import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;

public final class WorshipServiceFixture {

    public static final String DESCRIPTION = "Culto Dominical";
    public static final String ALT_DESCRIPTION = "Culto de Jovens";
    public static final boolean DEFAULT_IS_ACTIVE = true;

    private WorshipServiceFixture() {
    }

    public static WorshipService newDefaultWorshipService() {
        return WorshipService.newWorshipService(DESCRIPTION, DEFAULT_IS_ACTIVE);
    }

    public static WorshipService newWorshipService(final String description, final boolean isActive) {
        return WorshipService.newWorshipService(description, isActive);
    }

    public static WorshipServiceID worshipServiceId() {
        return TestIdsFixture.worshipServiceId();
    }

    public static WorshipServiceID worshipServiceId(final String id) {
        return TestIdsFixture.worshipServiceId(id);
    }
}
