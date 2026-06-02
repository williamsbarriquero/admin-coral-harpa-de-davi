package br.com.evoluwill.chd.admin.infrastructure.member.persistence;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class MemberWorshipDepartmentID implements Serializable {

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "worship_department_id", nullable = false)
    private String worshipDepartmentId;

    public MemberWorshipDepartmentID() {
    }

    private MemberWorshipDepartmentID(final String memberId, final String worshipDepartmentId) {
        this.memberId = memberId;
        this.worshipDepartmentId = worshipDepartmentId;
    }

    public static MemberWorshipDepartmentID from(final String memberId, final String worshipDepartmentId) {
        return new MemberWorshipDepartmentID(memberId, worshipDepartmentId);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final MemberWorshipDepartmentID that = (MemberWorshipDepartmentID) o;
        return Objects.equals(getMemberId(), that.getMemberId())
                && Objects.equals(getWorshipDepartmentId(), that.getWorshipDepartmentId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMemberId(), getWorshipDepartmentId());
    }

    public String getMemberId() {
        return memberId;
    }

    public MemberWorshipDepartmentID setMemberId(String memberId) {
        this.memberId = memberId;
        return this;
    }

    public String getWorshipDepartmentId() {
        return worshipDepartmentId;
    }

    public MemberWorshipDepartmentID setWorshipDepartmentId(String worshipDepartmentId) {
        this.worshipDepartmentId = worshipDepartmentId;
        return this;
    }
}
