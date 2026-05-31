package br.com.evoluwill.chd.application.usecases.member.retrieve.list;

import br.com.evoluwill.chd.application.usecases.UseCase;
import br.com.evoluwill.chd.domain.pagination.Pagination;
import br.com.evoluwill.chd.domain.pagination.SearchQuery;

public abstract class ListMemberUseCase extends UseCase<SearchQuery, Pagination<MemberListOutput>> {
}
