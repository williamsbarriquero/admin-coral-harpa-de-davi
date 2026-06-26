package br.com.evoluwill.chd.admin.domain.fixture;

import java.util.List;

import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;

public final class TestIdsFixture {

    public static final String FIXED_ID = "123";
    public static final String SECOND_ID = "456";
    public static final String NOT_FOUND_ID = "not-found";

    private TestIdsFixture() {
    }

    public static List<String> defaultWorshipDepartmentIdValues() {
        return List.of(FIXED_ID, SECOND_ID);
    }

    public static List<WorshipDepartmentID> defaultWorshipDepartmentIds() {
        return List.of(worshipDepartmentId(), worshipDepartmentId(SECOND_ID));
    }

    public static MemberID memberId() {
        return MemberID.from(FIXED_ID);
    }

    public static MemberID memberId(final String id) {
        return MemberID.from(id);
    }

    public static WorshipDepartmentID worshipDepartmentId() {
        return WorshipDepartmentID.from(FIXED_ID);
    }

    public static WorshipDepartmentID worshipDepartmentId(final String id) {
        return WorshipDepartmentID.from(id);
    }

    public static WorshipServiceID worshipServiceId() {
        return WorshipServiceID.from(FIXED_ID);
    }

    public static WorshipServiceID worshipServiceId(final String id) {
        return WorshipServiceID.from(id);
    }
}
