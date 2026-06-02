package br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public record MemberListOutput(
                String id,
                String name,
                String phone,
                LocalDate birthDate,
                boolean isActive,
                MemberType type,
                List<String> worshipDepartments,
                Instant createdAt,
                Instant updatedAt,
                Instant deletedAt) {

        public static MemberListOutput from(final Member member) {
                return new MemberListOutput(
                                member.getId().getValue(),
                                member.getName(),
                                member.getPhone(),
                                member.getBirthDate(),
                                member.isActive(),
                                member.getType(),
                                member.getWorshipDepartments().stream()
                                                .map(WorshipDepartmentID::getValue)
                                                .toList(),
                                member.getCreatedAt(),
                                member.getUpdatedAt(),
                                member.getDeletedAt());
        }
}
