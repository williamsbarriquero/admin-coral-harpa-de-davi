package br.com.evoluwill.chd.admin.infrastructure.fixture;

import java.util.List;

import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.infrastructure.member.models.CreateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.models.UpdateMemberRequest;

public final class MemberRequestFixture {

    private MemberRequestFixture() {
    }

    public static CreateMemberRequest defaultCreateRequest() {
        return new CreateMemberRequest(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.DEFAULT_TYPE,
                List.of());
    }

    public static CreateMemberRequest defaultCreateRequestWithWorshipDepartments() {
        return new CreateMemberRequest(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.DEFAULT_TYPE,
                TestIdsFixture.defaultWorshipDepartmentIdValues());
    }

    public static UpdateMemberRequest defaultUpdateRequestWithWorshipDepartments() {
        return new UpdateMemberRequest(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.DEFAULT_TYPE,
                TestIdsFixture.defaultWorshipDepartmentIdValues());
    }

    public static CreateMemberRequest createRequest(
            final String name,
            final String phone,
            final java.time.LocalDate birthDate,
            final Boolean active,
            final MemberType type,
            final List<String> worshipDepartments) {
        return new CreateMemberRequest(name, phone, birthDate, active, type, worshipDepartments);
    }

    public static UpdateMemberRequest defaultUpdateRequest() {
        return new UpdateMemberRequest(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.DEFAULT_TYPE,
                List.of());
    }

    public static String fixedMemberIdValue() {
        return TestIdsFixture.FIXED_ID;
    }
}
