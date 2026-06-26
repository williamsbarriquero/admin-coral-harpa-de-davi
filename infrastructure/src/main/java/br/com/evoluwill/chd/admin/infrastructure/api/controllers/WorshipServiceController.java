package br.com.evoluwill.chd.admin.infrastructure.api.controllers;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete.DeleteWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get.GetWorshipServiceByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list.ListWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.infrastructure.api.WorshipServiceAPI;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.CreateWorshipServiceRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.UpdateWorshipServiceRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.WorshipServiceResponse;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.presenters.WorshipServiceApiPresenter;

@RestController
public class WorshipServiceController implements WorshipServiceAPI {

    private final CreateWorshipServiceUseCase createWorshipServiceUseCase;
    private final DeleteWorshipServiceUseCase deleteWorshipServiceUseCase;
    private final GetWorshipServiceByIdUseCase getWorshipServiceByIdUseCase;
    private final ListWorshipServiceUseCase listWorshipServiceUseCase;
    private final UpdateWorshipServiceUseCase updateWorshipServiceUseCase;

    public WorshipServiceController(
            final CreateWorshipServiceUseCase createWorshipServiceUseCase,
            final DeleteWorshipServiceUseCase deleteWorshipServiceUseCase,
            final GetWorshipServiceByIdUseCase getWorshipServiceByIdUseCase,
            final ListWorshipServiceUseCase listWorshipServiceUseCase,
            final UpdateWorshipServiceUseCase updateWorshipServiceUseCase) {
        this.createWorshipServiceUseCase = createWorshipServiceUseCase;
        this.deleteWorshipServiceUseCase = deleteWorshipServiceUseCase;
        this.getWorshipServiceByIdUseCase = getWorshipServiceByIdUseCase;
        this.listWorshipServiceUseCase = listWorshipServiceUseCase;
        this.updateWorshipServiceUseCase = updateWorshipServiceUseCase;
    }

    @Override
    public ResponseEntity<CreateWorshipServiceOutput> create(final CreateWorshipServiceRequest input) {
        final var aCommand = CreateWorshipServiceCommand.with(
                input.description(),
                input.isActive());

        final var output = this.createWorshipServiceUseCase.execute(aCommand);

        return ResponseEntity.created(URI.create("/worship-services/" + output.id())).body(output);
    }

    @Override
    public Pagination<WorshipServiceResponse> list(
            final String search,
            final int page,
            final int perPage,
            final String sort,
            final String direction) {
        return this.listWorshipServiceUseCase.execute(new SearchQuery(page, perPage, search, sort, direction))
                .map(WorshipServiceApiPresenter::present);
    }

    @Override
    public WorshipServiceResponse getById(final String id) {
        return WorshipServiceApiPresenter.present(this.getWorshipServiceByIdUseCase.execute(id));
    }

    @Override
    public ResponseEntity<UpdateWorshipServiceOutput> updateById(
            final String id,
            final UpdateWorshipServiceRequest input) {
        final var aCommand = UpdateWorshipServiceCommand.with(
                id,
                input.description());

        final var output = this.updateWorshipServiceUseCase.execute(aCommand);

        return ResponseEntity.ok(output);
    }

    @Override
    public void deleteById(final String id) {
        this.deleteWorshipServiceUseCase.execute(id);
    }
}
