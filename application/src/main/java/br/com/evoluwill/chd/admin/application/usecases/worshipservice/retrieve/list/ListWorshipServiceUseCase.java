package br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list;

import br.com.evoluwill.chd.admin.application.usecases.UseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.WorshipServiceOutput;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;

public abstract class ListWorshipServiceUseCase
        extends UseCase<SearchQuery, Pagination<WorshipServiceOutput>> {
}
