package br.com.evoluwill.chd.admin.infrastructure.api;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.evoluwill.chd.admin.ControllerTest;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.delete.DeleteMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.GetMemberByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.MemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.ListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.MemberListOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.validation.Error;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.api.controllers.MemberController;
import br.com.evoluwill.chd.admin.infrastructure.api.exceptionhandler.GlobalExceptionHandler;
import br.com.evoluwill.chd.admin.infrastructure.member.models.CreateMemberRequest;
import br.com.evoluwill.chd.admin.infrastructure.member.models.UpdateMemberRequest;
import tools.jackson.databind.ObjectMapper;

@ControllerTest(controllers = MemberController.class)
@Import(GlobalExceptionHandler.class)
class MemberAPITest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private CreateMemberUseCase createMemberUseCase;

    @MockitoBean
    private GetMemberByIdUseCase getMemberByIdUseCase;

    @MockitoBean
    private UpdateMemberUseCase updateMemberUseCase;

    @MockitoBean
    private DeleteMemberUseCase deleteMemberUseCase;

    @MockitoBean
    private ListMemberUseCase listMemberUseCase;

    @Test
    void givenAValidCommand_whenCallsCreateMember_shouldReturnMemberId() throws Exception {
        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of("123", "456");
        final var expectedIsActive = true;
        final var expectedId = "123";

        final var aCommand = new CreateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(createMemberUseCase.execute(any()))
                .thenReturn(CreateMemberOutput.from(expectedId));

        final var aRequest = post("/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest)
                .andDo(print());

        response.andExpect(status().isCreated())
                .andExpect(header().string("Location", "/members/" + expectedId))
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", equalTo(expectedId)));

        verify(createMemberUseCase).execute(argThat(cmd
                -> Objects.equals(expectedName, cmd.name())
                && Objects.equals(expectedIsActive, cmd.isActive())
                && Objects.equals(expectedPhone, cmd.phone())
                && Objects.equals(expectedBirthDate, cmd.birthDate())
                && Objects.equals(expectedMemberType, cmd.memberType())
                && Objects.equals(expectedWorshipDepartments, cmd.worshipDepartments())));
    }

    @Test
    void givenAnInvalidName_whenCallsCreateMember_shouldReturnNotification() throws Exception {
        final String expectedName = null;
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of("123", "456");
        final var expectedIsActive = true;
        final var expectedErrorMessage = "'name' should not be null";

        final var aCommand = new CreateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(createMemberUseCase.execute(any()))
                .thenThrow(new NotificationException("Error", Notification.create(new Error(expectedErrorMessage))));

        final var aRequest = post("/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest)
                .andDo(print());

        response.andExpect(status().isUnprocessableEntity())
                .andExpect(header().string("Location", nullValue()))
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

        verify(createMemberUseCase).execute(argThat(cmd
                -> Objects.equals(expectedName, cmd.name())
                && Objects.equals(expectedIsActive, cmd.isActive())
                && Objects.equals(expectedPhone, cmd.phone())
                && Objects.equals(expectedBirthDate, cmd.birthDate())
                && Objects.equals(expectedMemberType, cmd.memberType())
                && Objects.equals(expectedWorshipDepartments, cmd.worshipDepartments())));
    }

    @Test
    void givenAValidId_whenCallsGetMemberById_shouldReturnMember() throws Exception {
        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedWorshipDepartments = List.of("123", "456");
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.LEADER;

        final var aMember = Member.newMember(
                expectedName, expectedPhone, expectedBirthDate, expectedIsActive, expectedMemberType);
        aMember.addWorshipDepartments(expectedWorshipDepartments.stream()
                .map(WorshipDepartmentID::from)
                .toList());

        final var expectedId = aMember.getId().getValue();

        when(getMemberByIdUseCase.execute(any()))
                .thenReturn(MemberOutput.from(aMember));

        final var aRequest = get("/members/{id}", expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", equalTo(expectedId)))
                .andExpect(jsonPath("$.name", equalTo(expectedName)))
                .andExpect(jsonPath("$.phone", equalTo(expectedPhone)))
                .andExpect(jsonPath("$.birth_date", equalTo(expectedBirthDate.toString())))
                .andExpect(jsonPath("$.worship_departments", equalTo(expectedWorshipDepartments)))
                .andExpect(jsonPath("$.active", equalTo(expectedIsActive)))
                .andExpect(jsonPath("$.type", equalTo(expectedMemberType.name())))
                .andExpect(jsonPath("$.created_at").exists())
                .andExpect(jsonPath("$.updated_at").exists())
                .andExpect(jsonPath("$.deleted_at").exists());

        verify(getMemberByIdUseCase).execute(eq(expectedId));
    }

    @Test
    void givenAnInvalidId_whenCallsGetMemberById_shouldReturnNotFound() throws Exception {
        final var expectedErrorMessage = "Member with ID 123 was not found";
        final var expectedId = MemberID.from("123");

        when(getMemberByIdUseCase.execute(any()))
                .thenThrow(NotFoundException.with(Member.class, expectedId));

        final var aRequest = get("/members/{id}", expectedId.getValue())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

        verify(getMemberByIdUseCase).execute(eq(expectedId.getValue()));
    }

    @Test
    void givenAValidCommand_whenCallsUpdateMember_shouldReturnMemberId() throws Exception {
        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedWorshipDepartments = List.of("123", "456");
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;

        final var aMember = Member.newMember(
                expectedName, expectedPhone, expectedBirthDate, expectedIsActive, expectedMemberType);
        final var expectedId = aMember.getId().getValue();

        final var aCommand = new UpdateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(updateMemberUseCase.execute(any()))
                .thenReturn(UpdateMemberOutput.from(aMember));

        final var aRequest = put("/members/{id}", expectedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest)
                .andDo(print());

        response.andExpect(status().isOk())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", equalTo(expectedId)));

        verify(updateMemberUseCase).execute(argThat(cmd
                -> Objects.equals(expectedId, cmd.id())
                && Objects.equals(expectedName, cmd.name())
                && Objects.equals(expectedIsActive, cmd.isActive())
                && Objects.equals(expectedPhone, cmd.phone())
                && Objects.equals(expectedBirthDate, cmd.birthDate())
                && Objects.equals(expectedMemberType, cmd.memberType())
                && Objects.equals(expectedWorshipDepartments, cmd.worshipDepartments())));
    }

    @Test
    void givenAnInvalidName_whenCallsUpdateMember_shouldReturnNotification() throws Exception {
        final String expectedName = null;
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
        final var expectedWorshipDepartments = List.of("123", "456");
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedErrorMessage = "'name' should not be null";

        final var aMember = Member.newMember("John Doe", expectedPhone, expectedBirthDate, expectedIsActive, expectedMemberType);
        final var expectedId = aMember.getId().getValue();

        final var aCommand = new UpdateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(updateMemberUseCase.execute(any()))
                .thenThrow(new NotificationException("Error", Notification.create(new Error(expectedErrorMessage))));

        final var aRequest = put("/members/{id}", expectedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest)
                .andDo(print());

        response.andExpect(status().isUnprocessableEntity())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

        verify(updateMemberUseCase).execute(argThat(cmd
                -> Objects.equals(expectedId, cmd.id())
                && Objects.equals(expectedName, cmd.name())
                && Objects.equals(expectedIsActive, cmd.isActive())
                && Objects.equals(expectedPhone, cmd.phone())
                && Objects.equals(expectedBirthDate, cmd.birthDate())
                && Objects.equals(expectedMemberType, cmd.memberType())
                && Objects.equals(expectedWorshipDepartments, cmd.worshipDepartments())));
    }

    @Test
    void givenAValidId_whenCallsDeleteMember_shouldBeOK() throws Exception {
        final var expectedId = "123";

        doNothing()
                .when(deleteMemberUseCase).execute(any());

        final var aRequest = delete("/members/{id}", expectedId)
                .accept(MediaType.APPLICATION_JSON);

        final var result = this.mvc.perform(aRequest);

        result.andExpect(status().isNoContent());

        verify(deleteMemberUseCase).execute(eq(expectedId));
    }

    @Test
    void givenValidParams_whenCallsListMembers_shouldReturnMembers() throws Exception {
        final var aMember = Member.newMember(
                "John Doe", "11999999999", LocalDate.of(1990, 1, 1), false, MemberType.COMPONENT);
        aMember.addWorshipDepartments(List.of(WorshipDepartmentID.from("123")));

        final var expectedPage = 0;
        final var expectedPerPage = 10;
        final var expectedTerms = "john";
        final var expectedSort = "name";
        final var expectedDirection = "asc";

        final var expectedItemsCount = 1;
        final var expectedTotal = 1;

        final var expectedItems = List.of(MemberListOutput.from(aMember));

        when(listMemberUseCase.execute(any()))
                .thenReturn(new Pagination<>(expectedPage, expectedPerPage, expectedTotal, expectedItems));

        final var aRequest = get("/members")
                .queryParam("page", String.valueOf(expectedPage))
                .queryParam("perPage", String.valueOf(expectedPerPage))
                .queryParam("sort", expectedSort)
                .queryParam("dir", expectedDirection)
                .queryParam("search", expectedTerms)
                .accept(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(expectedPage)))
                .andExpect(jsonPath("$.per_page", equalTo(expectedPerPage)))
                .andExpect(jsonPath("$.total", equalTo((int) expectedTotal)))
                .andExpect(jsonPath("$.items", hasSize(expectedItemsCount)))
                .andExpect(jsonPath("$.items[0].id", equalTo(aMember.getId().getValue())))
                .andExpect(jsonPath("$.items[0].name", equalTo(aMember.getName())))
                .andExpect(jsonPath("$.items[0].phone", equalTo(aMember.getPhone())))
                .andExpect(jsonPath("$.items[0].birth_date", equalTo(aMember.getBirthDate().toString())))
                .andExpect(jsonPath("$.items[0].active", equalTo(aMember.isActive())))
                .andExpect(jsonPath("$.items[0].type", equalTo(aMember.getType().name())))
                .andExpect(jsonPath("$.items[0].worship_departments", equalTo(List.of("123"))))
                .andExpect(jsonPath("$.items[0].created_at").exists())
                .andExpect(jsonPath("$.items[0].deleted_at").exists());

        verify(listMemberUseCase).execute(argThat(query
                -> Objects.equals(expectedPage, query.page())
                && Objects.equals(expectedPerPage, query.perPage())
                && Objects.equals(expectedDirection, query.direction())
                && Objects.equals(expectedSort, query.sort())
                && Objects.equals(expectedTerms, query.terms())));
    }
}
