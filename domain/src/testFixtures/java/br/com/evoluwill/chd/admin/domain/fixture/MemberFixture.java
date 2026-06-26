package br.com.evoluwill.chd.admin.domain.fixture;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public final class MemberFixture {

    public static final String NAME = "John Doe";
    public static final String PHONE = "11999999999";
    public static final LocalDate BIRTH_DATE = LocalDate.of(1990, 1, 1);

    public static final String ALT_NAME = "Jane Doe";
    public static final String ALT_PHONE = "11888888888";
    public static final LocalDate ALT_BIRTH_DATE = LocalDate.of(1985, 5, 20);

    public static final boolean DEFAULT_IS_ACTIVE = true;
    public static final MemberType DEFAULT_TYPE = MemberType.COMPONENT;
    public static final MemberType ALT_TYPE = MemberType.LEADER;

    private MemberFixture() {
    }

    public static Member newAltMember() {
        return Member.newMember(ALT_NAME, ALT_PHONE, ALT_BIRTH_DATE, DEFAULT_IS_ACTIVE, ALT_TYPE);
    }

    public static Member newDefaultMember() {
        return Member.newMember(NAME, PHONE, BIRTH_DATE, DEFAULT_IS_ACTIVE, DEFAULT_TYPE);
    }

    public static Member newMember(
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean active,
            final MemberType type) {
        return Member.newMember(name, phone, birthDate, active, type);
    }

    public static Member newMemberWithId(
            final String id,
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean active,
            final MemberType type) {
        return Member.with(
                MemberID.from(id),
                name,
                phone,
                birthDate,
                active,
                type,
                new ArrayList<>(),
                InstantUtils.now(),
                InstantUtils.now(),
                null);
    }

    public static Member newMemberWithId(
            final String id,
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean active,
            final MemberType type,
            final List<WorshipDepartmentID> worshipDepartments,
            final Instant createdAt,
            final Instant updatedAt) {
        return Member.with(
                MemberID.from(id),
                name,
                phone,
                birthDate,
                active,
                type,
                worshipDepartments,
                createdAt,
                updatedAt,
                null);
    }
}
