package br.com.evoluwill.chd.admin.infrastructure.api;

import java.util.List;
import java.util.Objects;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.evoluwill.chd.admin.ControllerTest;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.delete.DeleteMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.GetMemberByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.ListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberOutput;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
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
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;
import br.com.evoluwill.chd.admin.infrastructure.fixture.ApiPathsFixture;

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
    @DisplayName("Given a valid command, when calls create member, should return member id")
    void testGivenAValidCommandWhenCallsCreateMemberShouldReturnMemberId() throws Exception {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = true;
        final var expectedId = TestIdsFixture.FIXED_ID;

        final var aCommand = new CreateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(createMemberUseCase.execute(any()))
                .thenReturn(CreateMemberOutput.from(expectedId));

        final var aRequest = post(ApiPathsFixture.MEMBERS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isCreated())
                .andExpect(header().string("Location", ApiPathsFixture.memberLocation(expectedId)))
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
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
    @DisplayName("Given an invalid name, when calls create member, should return notification")
    void testGivenAnInvalidNameWhenCallsCreateMemberShouldReturnNotification() throws Exception {
        final String expectedName = null;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = true;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var aCommand = new CreateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(createMemberUseCase.execute(any()))
                .thenThrow(new NotificationException(TestMessagesFixture.NOTIFICATION_ERROR, Notification.create(new Error(expectedErrorMessage))));

        final var aRequest = post(ApiPathsFixture.MEMBERS)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isUnprocessableEntity())
                .andExpect(header().string("Location", nullValue()))
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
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
    @DisplayName("Given a valid id, when calls get member by id, should return member")
    void testGivenAValidIdWhenCallsGetMemberByIdShouldReturnMember() throws Exception {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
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

        final var aRequest = get(ApiPathsFixture.MEMBERS_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isOk())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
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
    @DisplayName("Given an invalid id, when calls get member by id, should return not found")
    void testGivenAnInvalidIdWhenCallsGetMemberByIdShouldReturnNotFound() throws Exception {
        final var expectedErrorMessage = TestMessagesFixture.memberNotFoundMessage();
        final var expectedId = TestIdsFixture.memberId();

        when(getMemberByIdUseCase.execute(any()))
                .thenThrow(NotFoundException.with(Member.class, expectedId));

        final var aRequest = get(ApiPathsFixture.MEMBERS_BY_ID, expectedId.getValue())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isNotFound())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

        verify(getMemberByIdUseCase).execute(eq(expectedId.getValue()));
    }

    @Test
    @DisplayName("Given a valid command, when calls update member, should return member id")
    void testGivenAValidCommandWhenCallsUpdateMemberShouldReturnMemberId() throws Exception {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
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

        final var aRequest = put(ApiPathsFixture.MEMBERS_BY_ID, expectedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isOk())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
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
    @DisplayName("Given an invalid name, when calls update member, should return notification")
    void testGivenAnInvalidNameWhenCallsUpdateMemberShouldReturnNotification() throws Exception {
        final String expectedName = null;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedWorshipDepartments = TestIdsFixture.defaultWorshipDepartmentIdValues();
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var aMember = Member.newMember(MemberFixture.NAME, expectedPhone, expectedBirthDate, expectedIsActive, expectedMemberType);
        final var expectedId = aMember.getId().getValue();

        final var aCommand = new UpdateMemberRequest(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        when(updateMemberUseCase.execute(any()))
                .thenThrow(new NotificationException(TestMessagesFixture.NOTIFICATION_ERROR, Notification.create(new Error(expectedErrorMessage))));

        final var aRequest = put(ApiPathsFixture.MEMBERS_BY_ID, expectedId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(aRequest);

        response.andExpect(status().isUnprocessableEntity())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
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
    @DisplayName("Given a valid id, when calls delete member, should be o k")
    void testGivenAValidIdWhenCallsDeleteMemberShouldBeOK() throws Exception {
        final var expectedId = TestIdsFixture.FIXED_ID;

        doNothing()
                .when(deleteMemberUseCase).execute(any());

        final var aRequest = delete(ApiPathsFixture.MEMBERS_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON);

        final var result = this.mvc.perform(aRequest);

        result.andExpect(status().isNoContent());

        verify(deleteMemberUseCase).execute(eq(expectedId));
    }

    @Test
    @DisplayName("Given valid params, when calls list members, should return members")
    void testGivenValidParamsWhenCallsListMembersShouldReturnMembers() throws Exception {
        final var aMember = Member.newMember(
                MemberFixture.NAME, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, false, MemberType.COMPONENT);
        aMember.addWorshipDepartments(List.of(TestIdsFixture.worshipDepartmentId()));

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = PaginationFixture.SEARCH_JOHN;
        final var expectedSort = PaginationFixture.SORT_NAME;
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;

        final var expectedItemsCount = 1;
        final var expectedTotal = 1;

        final var expectedItems = List.of(MemberOutput.from(aMember));

        when(listMemberUseCase.execute(any()))
                .thenReturn(new Pagination<>(expectedPage, expectedPerPage, expectedTotal, expectedItems));

        final var aRequest = get(ApiPathsFixture.MEMBERS)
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
                .andExpect(jsonPath("$.items[0].worship_departments", equalTo(List.of(TestIdsFixture.FIXED_ID))))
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
