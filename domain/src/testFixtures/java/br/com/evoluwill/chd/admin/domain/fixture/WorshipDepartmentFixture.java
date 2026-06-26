package br.com.evoluwill.chd.admin.domain.fixture;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public final class WorshipDepartmentFixture {

    public static final String NAME = "Coral";
    public static final String NAME_LOUVOR = "Louvor";
    public static final String NAME_INFANTIL = "Infantil";
    public static final boolean DEFAULT_IS_ACTIVE = true;

    private WorshipDepartmentFixture() {
    }

    public static WorshipDepartment newDefaultWorshipDepartment() {
        return WorshipDepartment.newWorshipDepartment(NAME, DEFAULT_IS_ACTIVE);
    }

    public static WorshipDepartment newWorshipDepartment(final String name, final boolean isActive) {
        return WorshipDepartment.newWorshipDepartment(name, isActive);
    }

    public static WorshipDepartmentID worshipDepartmentId() {
        return TestIdsFixture.worshipDepartmentId();
    }

    public static WorshipDepartmentID worshipDepartmentId(final String id) {
        return TestIdsFixture.worshipDepartmentId(id);
    }
}
