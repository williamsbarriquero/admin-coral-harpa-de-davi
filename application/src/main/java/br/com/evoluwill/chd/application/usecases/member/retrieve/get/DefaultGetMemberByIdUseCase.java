package br.com.evoluwill.chd.application.usecases.member.retrieve.get;

import java.util.Objects;

import br.com.evoluwill.chd.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.domain.member.Member;
import br.com.evoluwill.chd.domain.member.MemberGateway;
import br.com.evoluwill.chd.domain.member.MemberID;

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
                .orElseThrow(() -> NotFoundException.with(Member.class, memberId));
    }
}
