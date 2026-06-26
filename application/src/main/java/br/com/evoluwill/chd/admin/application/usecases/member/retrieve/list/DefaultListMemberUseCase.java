package br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list;

import java.util.Objects;

import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;

public class DefaultListMemberUseCase extends ListMemberUseCase {

    private final MemberGateway memberGateway;

    public DefaultListMemberUseCase(final MemberGateway memberGateway) {
        this.memberGateway = Objects.requireNonNull(memberGateway);
    }

    @Override
    public Pagination<MemberOutput> execute(final SearchQuery query) {
        return this.memberGateway.findAll(query)
                .map(MemberOutput::from);
    }
}
