package br.com.evoluwill.chd.admin.domain.member;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.AggregateRoot;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.utils.InstantUtils;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class Member extends AggregateRoot<MemberID> {

    private String name;
    private String phone;
    private LocalDate birthDate;
    private boolean active;
    private MemberType type;
    private List<WorshipDepartmentID> worshipDepartments;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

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
        super(id);
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.active = active;
        this.type = type;
        this.worshipDepartments = worshipDepartments;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
        selfValidate();
    }

    public static Member newMember(
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean isActive,
            final MemberType memberType) {

        final var id = MemberID.unique();
        final var now = InstantUtils.now();
        final var deletedAt = isActive ? null : now;
        final var type = memberType != null ? memberType : MemberType.COMPONENT;
        return new Member(id, name, phone, birthDate, isActive, type, new ArrayList<>(), now, now, deletedAt);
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
        if (isActive) {
            activate();
        } else {
            deactivate();
        }
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.type = memberType;
        this.worshipDepartments = worshipDepartments;
        this.updatedAt = InstantUtils.now();
        selfValidate();
        return this;
    }

    public Member deactivate() {
        if (getDeletedAt() == null) {
            this.deletedAt = InstantUtils.now();
        }
        this.active = false;
        this.updatedAt = InstantUtils.now();
        return this;
    }

    public Member activate() {
        this.deletedAt = null;
        this.active = true;
        this.updatedAt = InstantUtils.now();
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

    public boolean isActive() {
        return active;
    }

    public MemberType getType() {
        return type;
    }

    public List<WorshipDepartmentID> getWorshipDepartments() {
        return Collections.unmodifiableList(worshipDepartments);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    private void selfValidate() {
        final var notification = Notification.create();
        validate(notification);

        if (notification.hasError()) {
            throw new NotificationException("Failed to create a Aggregate Member", notification);
        }
    }

    public Member addWorshipDepartment(final WorshipDepartmentID worshipDepartmentID) {
        if (worshipDepartmentID == null) {
            return this;
        }
        this.worshipDepartments.add(worshipDepartmentID);
        this.updatedAt = InstantUtils.now();
        return this;
    }

    public Member addWorshipDepartments(final List<WorshipDepartmentID> worshipDepartments) {
        if (worshipDepartments == null || worshipDepartments.isEmpty()) {
            return this;
        }
        this.worshipDepartments.addAll(worshipDepartments);
        this.updatedAt = InstantUtils.now();
        return this;
    }

    public Member removeWorshipDepartment(final WorshipDepartmentID worshipDepartmentID) {
        if (worshipDepartmentID == null) {
            return this;
        }
        this.worshipDepartments.remove(worshipDepartmentID);
        this.updatedAt = InstantUtils.now();
        return this;
    }
}
