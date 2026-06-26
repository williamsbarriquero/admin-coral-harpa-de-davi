package br.com.evoluwill.chd.admin.infrastructure.api.controllers;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.GetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.ListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.infrastructure.api.WorshipDepartmentAPI;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.CreateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.UpdateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.WorshipDepartmentResponse;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.presenters.WorshipDepartmentApiPresenter;

@RestController
public class WorshipDepartmentController implements WorshipDepartmentAPI {

    private final CreateWorshipDepartmentUseCase createWorshipDepartmentUseCase;
    private final DeleteWorshipDepartmentUseCase deleteWorshipDepartmentUseCase;
    private final GetWorshipDepartmentByIdUseCase getWorshipDepartmentByIdUseCase;
    private final ListWorshipDepartmentUseCase listWorshipDepartmentUseCase;
    private final UpdateWorshipDepartmentUseCase updateWorshipDepartmentUseCase;

    public WorshipDepartmentController(
            final CreateWorshipDepartmentUseCase createWorshipDepartmentUseCase,
            final DeleteWorshipDepartmentUseCase deleteWorshipDepartmentUseCase,
            final GetWorshipDepartmentByIdUseCase getWorshipDepartmentByIdUseCase,
            final ListWorshipDepartmentUseCase listWorshipDepartmentUseCase,
            final UpdateWorshipDepartmentUseCase updateWorshipDepartmentUseCase) {
        this.createWorshipDepartmentUseCase = createWorshipDepartmentUseCase;
        this.deleteWorshipDepartmentUseCase = deleteWorshipDepartmentUseCase;
        this.getWorshipDepartmentByIdUseCase = getWorshipDepartmentByIdUseCase;
        this.listWorshipDepartmentUseCase = listWorshipDepartmentUseCase;
        this.updateWorshipDepartmentUseCase = updateWorshipDepartmentUseCase;
    }

    @Override
    public ResponseEntity<CreateWorshipDepartmentOutput> create(final CreateWorshipDepartmentRequest input) {
        final var aCommand = CreateWorshipDepartmentCommand.with(
                input.name(),
                input.isActive());

        final var output = this.createWorshipDepartmentUseCase.execute(aCommand);

        return ResponseEntity.created(URI.create("/worship-departments/" + output.id())).body(output);
    }

    @Override
    public List<WorshipDepartmentResponse> list() {
        return this.listWorshipDepartmentUseCase.execute(null).stream()
                .map(WorshipDepartmentApiPresenter::present)
                .toList();
    }

    @Override
    public WorshipDepartmentResponse getById(final String id) {
        return WorshipDepartmentApiPresenter.present(this.getWorshipDepartmentByIdUseCase.execute(id));
    }

    @Override
    public ResponseEntity<UpdateWorshipDepartmentOutput> updateById(
            final String id,
            final UpdateWorshipDepartmentRequest input) {
        final var aCommand = UpdateWorshipDepartmentCommand.with(
                id,
                input.name(),
                input.isActive());

        final var output = this.updateWorshipDepartmentUseCase.execute(aCommand);

        return ResponseEntity.ok(output);
    }

    @Override
    public void deleteById(final String id) {
        this.deleteWorshipDepartmentUseCase.execute(id);
    }
}
