package br.com.evoluwill.chd.admin.domain.member;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.ActivatableAggregateRoot;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class Member extends ActivatableAggregateRoot<MemberID> {

    private static final String VALIDATION_FAILURE_MESSAGE = "Failed to create a Aggregate Member";

    private String name;
    private String phone;
    private LocalDate birthDate;
    private MemberType type;
    private List<WorshipDepartmentID> worshipDepartments;

    private Member(
            final MemberID id,
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean active,
            final MemberType type,
            final List<WorshipDepartmentID> worshipDepartments,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        super(id, active, createdAt, updatedAt, deletedAt);
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.type = type;
        this.worshipDepartments = worshipDepartments;
        selfValidate(VALIDATION_FAILURE_MESSAGE);
    }

    public static Member newMember(
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean isActive,
            final MemberType memberType) {

        final var id = MemberID.unique();
        final var now = InstantUtils.now();
        final var type = memberType != null ? memberType : MemberType.COMPONENT;
        return new Member(
                id,
                name,
                phone,
                birthDate,
                isActive,
                type,
                new ArrayList<>(),
                now,
                now,
                initialDeletedAt(isActive, now));
    }

    public static Member with(
            final MemberID id,
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean isActive,
            final MemberType memberType,
            final List<WorshipDepartmentID> worshipDepartments,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        return new Member(
                id,
                name,
                phone,
                birthDate,
                isActive,
                memberType,
                worshipDepartments,
                createdAt,
                updatedAt,
                deletedAt);
    }

    public static Member with(final Member member) {
        return new Member(
                member.id,
                member.name,
                member.phone,
                member.birthDate,
                member.active,
                member.type,
                new ArrayList<>(member.worshipDepartments),
                member.createdAt,
                member.updatedAt,
                member.deletedAt);
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new MemberValidator(this, handler).validate();
    }

    public Member update(
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean isActive,
            final MemberType memberType,
            final List<WorshipDepartmentID> worshipDepartments) {
        applyActivationState(isActive);
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.type = memberType;
        this.worshipDepartments = worshipDepartments;
        touchUpdatedAt();
        selfValidate(VALIDATION_FAILURE_MESSAGE);
        return this;
    }

    public Member deactivate() {
        markDeactivated();
        return this;
    }

    public Member activate() {
        markActivated();
        return this;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public MemberType getType() {
        return type;
    }

    public List<WorshipDepartmentID> getWorshipDepartments() {
        return Collections.unmodifiableList(worshipDepartments);
    }

    public Member addWorshipDepartment(final WorshipDepartmentID worshipDepartmentID) {
        if (worshipDepartmentID == null) {
            return this;
        }
        this.worshipDepartments.add(worshipDepartmentID);
        touchUpdatedAt();
        return this;
    }

    public Member addWorshipDepartments(final List<WorshipDepartmentID> worshipDepartments) {
        if (worshipDepartments == null || worshipDepartments.isEmpty()) {
            return this;
        }
        this.worshipDepartments.addAll(worshipDepartments);
        touchUpdatedAt();
        return this;
    }

    public Member removeWorshipDepartment(final WorshipDepartmentID worshipDepartmentID) {
        if (worshipDepartmentID == null) {
            return this;
        }
        this.worshipDepartments.remove(worshipDepartmentID);
        touchUpdatedAt();
        return this;
    }
}
