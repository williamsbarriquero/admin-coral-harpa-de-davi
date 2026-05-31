package br.com.evoluwill.chd.application.usecases.member.delete;

import java.util.Objects;

import br.com.evoluwill.chd.domain.member.MemberGateway;
import br.com.evoluwill.chd.domain.member.MemberID;

public class DefaultDeleteMemberUseCase extends DeleteMemberUseCase {

    private final MemberGateway memberGateway;

    public DefaultDeleteMemberUseCase(final MemberGateway memberGateway) {
        this.memberGateway = Objects.requireNonNull(memberGateway);
    }

    @Override
    public void execute(final String id) {
        this.memberGateway.deleteById(MemberID.from(id));
    }
}
