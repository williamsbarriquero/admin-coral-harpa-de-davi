package br.com.evoluwill.chd.admin.application.usecases.member.update;

import br.com.evoluwill.chd.admin.domain.member.Member;

public record UpdateMemberOutput(String id) {

    public static UpdateMemberOutput from(final Member member) {
        return new UpdateMemberOutput(member.getId().getValue());
    }
}
