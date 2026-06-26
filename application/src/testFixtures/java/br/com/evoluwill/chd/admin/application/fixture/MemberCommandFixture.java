package br.com.evoluwill.chd.admin.application.fixture;

import java.util.List;

import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberCommand;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberCommand;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;

public final class MemberCommandFixture {

    private MemberCommandFixture() {
    }

    public static CreateMemberCommand defaultCreateCommand() {
        return CreateMemberCommand.with(
                MemberFixture.NAME,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
                List.of());
    }

    public static CreateMemberCommand createCommandWithWorshipDepartments(final List<String> worshipDepartmentIds) {
        return CreateMemberCommand.with(
                MemberFixture.NAME,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
                worshipDepartmentIds);
    }

    public static UpdateMemberCommand defaultUpdateCommand(final MemberID id) {
        return UpdateMemberCommand.with(
                id.getValue(),
                MemberFixture.NAME,
                MemberFixture.DEFAULT_IS_ACTIVE,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
                List.of());
    }

    public static UpdateMemberCommand updateCommand(
            final String id,
            final String name,
            final Boolean isActive,
            final String phone,
            final java.time.LocalDate birthDate,
            final MemberType memberType,
            final List<String> worshipDepartments) {
        return UpdateMemberCommand.with(id, name, isActive, phone, birthDate, memberType, worshipDepartments);
    }

    public static String fixedMemberIdValue() {
        return TestIdsFixture.FIXED_ID;
    }

    public static String fixedWorshipDepartmentIdValue() {
        return TestIdsFixture.FIXED_ID;
    }
}
