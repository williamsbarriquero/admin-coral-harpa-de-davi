package br.com.evoluwill.chd.admin.application.usecases.member.create;

import br.com.evoluwill.chd.admin.domain.member.Member;

public record CreateMemberOutput(String id) {

    public static CreateMemberOutput from(final String id) {
        return new CreateMemberOutput(id);
    }

    public static CreateMemberOutput from(final Member member) {
        return new CreateMemberOutput(member.getId().getValue());
    }
}
