package br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list;

import br.com.evoluwill.chd.admin.application.usecases.UseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;

public abstract class ListMemberUseCase extends UseCase<SearchQuery, Pagination<MemberOutput>> {
}
