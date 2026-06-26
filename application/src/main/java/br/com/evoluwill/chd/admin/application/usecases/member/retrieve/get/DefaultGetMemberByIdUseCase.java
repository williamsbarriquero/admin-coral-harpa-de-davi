package br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get;

import java.util.Objects;

import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;

public class DefaultGetMemberByIdUseCase extends GetMemberByIdUseCase {

    private final MemberGateway memberGateway;

    public DefaultGetMemberByIdUseCase(final MemberGateway memberGateway) {
        this.memberGateway = Objects.requireNonNull(memberGateway);
    }

    @Override
    public MemberOutput execute(final String id) {
        final var memberId = MemberID.from(id);
        return this.memberGateway.findById(memberId)
                .map(MemberOutput::from)
                .orElseThrow(NotFoundException.supplier(Member.class, memberId));
    }
}
