package br.com.evoluwill.chd.admin.infrastructure.member.persistence;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import static jakarta.persistence.CascadeType.ALL;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import static jakarta.persistence.FetchType.EAGER;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity(name = "Member")
@Table(name = "members")
public class MemberJpaEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private MemberType type;

    @OneToMany(mappedBy = "member", cascade = ALL, fetch = EAGER, orphanRemoval = true)
    private Set<MemberWorshipDepartmentJpaEntity> worshipDepartments;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP(6)")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP(6)")
    private Instant updatedAt;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP(6)")
    private Instant deletedAt;

    public MemberJpaEntity() {
    }

    private MemberJpaEntity(
            final String id,
            final String name,
            final String phone,
            final LocalDate birthDate,
            final boolean active,
            final MemberType type,
            final Instant createdAt,
            final Instant updatedAt,
            final Instant deletedAt) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.birthDate = birthDate;
        this.active = active;
        this.type = type;
        this.worshipDepartments = new HashSet<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static MemberJpaEntity from(final Member member) {
        final var entity = new MemberJpaEntity(
                member.getId().getValue(),
                member.getName(),
                member.getPhone(),
                member.getBirthDate(),
                member.isActive(),
                member.getType(),
                member.getCreatedAt(),
                member.getUpdatedAt(),
                member.getDeletedAt());

        member.getWorshipDepartments()
                .forEach(entity::addWorshipDepartment);

        return entity;
    }

    public Member toAggregate() {
        return Member.with(
                MemberID.from(getId()),
                getName(),
                getPhone(),
                getBirthDate(),
                isActive(),
                getType(),
                getWorshipDepartmentIDs(),
                getCreatedAt(),
                getUpdatedAt(),
                getDeletedAt());
    }

    private void addWorshipDepartment(final WorshipDepartmentID worshipDepartmentId) {
        this.worshipDepartments.add(MemberWorshipDepartmentJpaEntity.from(this, worshipDepartmentId));
    }

    private void removeWorshipDepartment(final WorshipDepartmentID worshipDepartmentId) {
        this.worshipDepartments.remove(MemberWorshipDepartmentJpaEntity.from(this, worshipDepartmentId));
    }

    public String getId() {
        return id;
    }

    public MemberJpaEntity setId(String id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public MemberJpaEntity setName(String name) {
        this.name = name;
        return this;
    }

    public String getPhone() {
        return phone;
    }

    public MemberJpaEntity setPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public MemberJpaEntity setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
        return this;
    }

    public MemberType getType() {
        return type;
    }

    public MemberJpaEntity setType(MemberType type) {
        this.type = type;
        return this;
    }

    public boolean isActive() {
        return active;
    }

    public MemberJpaEntity setActive(boolean active) {
        this.active = active;
        return this;
    }

    public List<WorshipDepartmentID> getWorshipDepartmentIDs() {
        return getWorshipDepartments().stream()
                .map(it -> WorshipDepartmentID.from(it.getId().getWorshipDepartmentId()))
                .toList();
    }

    public Set<MemberWorshipDepartmentJpaEntity> getWorshipDepartments() {
        return worshipDepartments;
    }

    public MemberJpaEntity setWorshipDepartments(Set<MemberWorshipDepartmentJpaEntity> worshipDepartments) {
        this.worshipDepartments = worshipDepartments;
        return this;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public MemberJpaEntity setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public MemberJpaEntity setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public MemberJpaEntity setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
        return this;
    }
}
