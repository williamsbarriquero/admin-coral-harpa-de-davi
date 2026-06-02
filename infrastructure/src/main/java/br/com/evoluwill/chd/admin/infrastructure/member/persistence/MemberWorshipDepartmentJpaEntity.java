package br.com.evoluwill.chd.admin.infrastructure.member.persistence;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "members_worship_departments")
public class MemberWorshipDepartmentJpaEntity {

    @EmbeddedId
    private MemberWorshipDepartmentID id;

    @ManyToOne
    @MapsId("memberId")
    private MemberJpaEntity member;

    public MemberWorshipDepartmentJpaEntity() {
    }

    private MemberWorshipDepartmentJpaEntity(
            final MemberJpaEntity member,
            final WorshipDepartmentID worshipDepartmentId) {
        this.id = MemberWorshipDepartmentID.from(member.getId(), worshipDepartmentId.getValue());
        this.member = member;
    }

    public static MemberWorshipDepartmentJpaEntity from(
            final MemberJpaEntity member,
            final WorshipDepartmentID worshipDepartmentId) {
        return new MemberWorshipDepartmentJpaEntity(member, worshipDepartmentId);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final MemberWorshipDepartmentJpaEntity that = (MemberWorshipDepartmentJpaEntity) o;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    public MemberWorshipDepartmentID getId() {
        return id;
    }

    public MemberWorshipDepartmentJpaEntity setId(MemberWorshipDepartmentID id) {
        this.id = id;
        return this;
    }

    public MemberJpaEntity getMember() {
        return member;
    }

    public MemberWorshipDepartmentJpaEntity setMember(MemberJpaEntity member) {
        this.member = member;
        return this;
    }
}
