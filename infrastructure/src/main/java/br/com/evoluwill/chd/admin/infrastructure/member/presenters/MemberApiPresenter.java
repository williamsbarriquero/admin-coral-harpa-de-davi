package br.com.evoluwill.chd.admin.infrastructure.member.presenters;

import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.infrastructure.member.models.MemberResponse;

public interface MemberApiPresenter {

    static MemberResponse present(final MemberOutput output) {
        return new MemberResponse(
                output.id(),
                output.name(),
                output.phone(),
                output.birthDate(),
                output.isActive(),
                output.type(),
                output.worshipDepartments(),
                output.createdAt(),
                output.updatedAt(),
                output.deletedAt());
    }
}
