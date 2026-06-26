package br.com.evoluwill.chd.admin.infrastructure.api.controllers;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberCommand;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.delete.DeleteMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.GetMemberByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.ListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberCommand;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberUseCase;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.infrastructure.api.MemberAPI;
import br.com.evoluwill.chd.admin.infrastructure.member.models.CreateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.models.MemberResponse;
import br.com.evoluwill.chd.admin.infrastructure.member.models.UpdateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.presenters.MemberApiPresenter;

@RestController
public class MemberController implements MemberAPI {

    private final CreateMemberUseCase createMemberUseCase;
    private final DeleteMemberUseCase deleteMemberUseCase;
    private final GetMemberByIdUseCase getMemberByIdUseCase;
    private final ListMemberUseCase listMemberUseCase;
    private final UpdateMemberUseCase updateMemberUseCase;

    public MemberController(
            final CreateMemberUseCase createMemberUseCase,
            final DeleteMemberUseCase deleteMemberUseCase,
            final GetMemberByIdUseCase getMemberByIdUseCase,
            final ListMemberUseCase listMemberUseCase,
            final UpdateMemberUseCase updateMemberUseCase) {
        this.createMemberUseCase = createMemberUseCase;
        this.deleteMemberUseCase = deleteMemberUseCase;
        this.getMemberByIdUseCase = getMemberByIdUseCase;
        this.listMemberUseCase = listMemberUseCase;
        this.updateMemberUseCase = updateMemberUseCase;
    }

    @Override
    public ResponseEntity<CreateMemberOutput> create(final CreateMemberRequest input) {
        final var aCommand = CreateMemberCommand.with(
                input.name(),
                input.isActive(),
                input.phone(),
                input.birthDate(),
                input.type(),
                input.worshipDepartments());

        final var output = this.createMemberUseCase.execute(aCommand);

        return ResponseEntity.created(URI.create("/members/" + output.id())).body(output);
    }

    @Override
    public Pagination<MemberResponse> list(
            final String search,
            final int page,
            final int perPage,
            final String sort,
            final String direction) {
        return this.listMemberUseCase.execute(new SearchQuery(page, perPage, search, sort, direction))
                .map(MemberApiPresenter::present);
    }

    @Override
    public MemberResponse getById(final String id) {
        return MemberApiPresenter.present(this.getMemberByIdUseCase.execute(id));
    }

    @Override
    public ResponseEntity<UpdateMemberOutput> updateById(final String id, final UpdateMemberRequest input) {
        final var aCommand = UpdateMemberCommand.with(
                id,
                input.name(),
                input.isActive(),
                input.phone(),
                input.birthDate(),
                input.type(),
                input.worshipDepartments());

        final var output = this.updateMemberUseCase.execute(aCommand);

        return ResponseEntity.ok(output);
    }

    @Override
    public void deleteById(final String id) {
        this.deleteMemberUseCase.execute(id);
    }
}
