package br.com.evoluwill.chd.admin.application.usecases.member.update;

import java.time.LocalDate;
import java.util.List;

import br.com.evoluwill.chd.admin.domain.member.MemberType;

public record UpdateMemberCommand(
        String id,
        String name,
        String phone,
        LocalDate birthDate,
        boolean isActive,
        MemberType memberType,
        List<String> worshipDepartments) {

    public static UpdateMemberCommand with(
            String id,
            String name,
            Boolean isActive,
            String phone,
            LocalDate birthDate,
            MemberType memberType,
            List<String> worshipDepartments) {
        return new UpdateMemberCommand(
                id,
                name,
                phone,
                birthDate,
                isActive != null ? isActive : true,
                memberType,
                worshipDepartments);
    }
}
