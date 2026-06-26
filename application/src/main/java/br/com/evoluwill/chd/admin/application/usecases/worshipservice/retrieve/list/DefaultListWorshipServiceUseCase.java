package br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list;

import java.util.Objects;

import br.com.evoluwill.chd.admin.application.usecases.worshipservice.WorshipServiceOutput;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

public class DefaultListWorshipServiceUseCase extends ListWorshipServiceUseCase {

    private final WorshipServiceGateway worshipServiceGateway;

    public DefaultListWorshipServiceUseCase(final WorshipServiceGateway worshipServiceGateway) {
        this.worshipServiceGateway = Objects.requireNonNull(worshipServiceGateway);
    }

    @Override
    public Pagination<WorshipServiceOutput> execute(final SearchQuery query) {
        return this.worshipServiceGateway.findAll(query)
                .map(WorshipServiceOutput::from);
    }
}
