package br.com.evoluwill.chd.admin.domain.worshipservice;

import java.util.Optional;

import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;

public interface WorshipServiceGateway {
    WorshipService create(WorshipService worshipService);

    WorshipService update(WorshipService worshipService);

    Optional<WorshipService> findById(WorshipServiceID id);

    Pagination<WorshipService> findAll(SearchQuery query);
}
