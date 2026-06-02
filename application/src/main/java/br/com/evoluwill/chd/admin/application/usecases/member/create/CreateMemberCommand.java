package br.com.evoluwill.chd.admin.application.usecases.member.create;

import java.time.LocalDate;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.member.MemberType;

public record CreateMemberCommand(
        String name,
        String phone,
        LocalDate birthDate,
        boolean isActive,
        MemberType memberType,
        List<String> worshipDepartments) {

    public static CreateMemberCommand with(
            final String aName,
            final Boolean isActive,
            final String phone,
            final LocalDate birthDate,
            final MemberType memberType,
            final List<String> worshipDepartments) {
        return new CreateMemberCommand(
                aName,
                phone,
                birthDate,
                isActive != null ? isActive : true,
                memberType,
                worshipDepartments);
    }
}
