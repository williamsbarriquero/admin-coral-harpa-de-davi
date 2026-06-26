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
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete.DeleteWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get.GetWorshipServiceByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.WorshipServiceOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list.ListWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.validation.Error;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;
import br.com.evoluwill.chd.admin.infrastructure.api.controllers.WorshipServiceController;
import br.com.evoluwill.chd.admin.infrastructure.api.exceptionhandler.GlobalExceptionHandler;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.CreateWorshipServiceRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.UpdateWorshipServiceRequest;
import tools.jackson.databind.ObjectMapper;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;
import br.com.evoluwill.chd.admin.infrastructure.fixture.ApiPathsFixture;

@ControllerTest(controllers = WorshipServiceController.class)
@Import(GlobalExceptionHandler.class)
class WorshipServiceAPITest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private CreateWorshipServiceUseCase createWorshipServiceUseCase;

    @MockitoBean
    private GetWorshipServiceByIdUseCase getWorshipServiceByIdUseCase;

    @MockitoBean
    private UpdateWorshipServiceUseCase updateWorshipServiceUseCase;

    @MockitoBean
    private DeleteWorshipServiceUseCase deleteWorshipServiceUseCase;

    @MockitoBean
    private ListWorshipServiceUseCase listWorshipServiceUseCase;

    @Test
    @DisplayName("Given a valid command, when calls create worship service, should return worship service id")
    void testGivenAValidCommandWhenCallsCreateWorshipServiceShouldReturnWorshipServiceId() throws Exception {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;
        final var expectedId = TestIdsFixture.FIXED_ID;

        final var aCommand = new CreateWorshipServiceRequest(expectedDescription, expectedIsActive);

        when(createWorshipServiceUseCase.execute(any()))
                .thenReturn(CreateWorshipServiceOutput.from(expectedId));

        final var request = post(ApiPathsFixture.WORSHIP_SERVICES)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(request);

        response.andExpect(status().isCreated())
                .andExpect(header().string("Location", ApiPathsFixture.worshipServiceLocation(expectedId)))
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", equalTo(expectedId)));

        verify(createWorshipServiceUseCase).execute(argThat(cmd ->
                Objects.equals(expectedDescription, cmd.description())
                        && Objects.equals(expectedIsActive, cmd.isActive())));
    }

    @Test
    @DisplayName("Given an invalid description, when calls create worship service, should return notification")
    void testGivenAnInvalidDescriptionWhenCallsCreateWorshipServiceShouldReturnNotification() throws Exception {
        final String expectedDescription = null;
        final var expectedIsActive = true;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;

        final var aCommand = new CreateWorshipServiceRequest(expectedDescription, expectedIsActive);

        when(createWorshipServiceUseCase.execute(any()))
                .thenThrow(new NotificationException(TestMessagesFixture.NOTIFICATION_ERROR,
                        Notification.create(new Error(expectedErrorMessage))));

        final var request = post(ApiPathsFixture.WORSHIP_SERVICES)
                .contentType(MediaType.APPLICATION_JSON)
                .content(this.mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(request);

        response.andExpect(status().isUnprocessableEntity())
                .andExpect(header().string("Location", nullValue()))
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

        verify(createWorshipServiceUseCase).execute(argThat(cmd ->
                Objects.equals(expectedDescription, cmd.description())
                        && Objects.equals(expectedIsActive, cmd.isActive())));
    }

    @Test
    @DisplayName("Given a valid id, when calls get worship service by id, should return worship service")
    void testGivenAValidIdWhenCallsGetWorshipServiceByIdShouldReturnWorshipService() throws Exception {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var worshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);
        final var expectedId = worshipService.getId().getValue();

        when(getWorshipServiceByIdUseCase.execute(any()))
                .thenReturn(WorshipServiceOutput.from(worshipService));

        final var request = get(ApiPathsFixture.WORSHIP_SERVICES_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(request);

        response.andExpect(status().isOk())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", equalTo(expectedId)))
                .andExpect(jsonPath("$.description", equalTo(expectedDescription)))
                .andExpect(jsonPath("$.active", equalTo(expectedIsActive)))
                .andExpect(jsonPath("$.created_at", equalTo(worshipService.getCreatedAt().toString())))
                .andExpect(jsonPath("$.updated_at", equalTo(worshipService.getUpdatedAt().toString())))
                .andExpect(jsonPath("$.deleted_at").doesNotExist());

        verify(getWorshipServiceByIdUseCase).execute(eq(expectedId));
    }

    @Test
    @DisplayName("Given an invalid id, when calls get worship service by id, should return not found")
    void testGivenAnInvalidIdWhenCallsGetWorshipServiceByIdShouldReturnNotFound() throws Exception {
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage();
        final var expectedId = TestIdsFixture.worshipServiceId();

        when(getWorshipServiceByIdUseCase.execute(any()))
                .thenThrow(NotFoundException.with(WorshipService.class, expectedId));

        final var request = get(ApiPathsFixture.WORSHIP_SERVICES_BY_ID, expectedId.getValue())
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(request);

        response.andExpect(status().isNotFound())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

        verify(getWorshipServiceByIdUseCase).execute(eq(expectedId.getValue()));
    }

    @Test
    @DisplayName("Given a valid command, when calls update worship service, should return worship service id")
    void testGivenAValidCommandWhenCallsUpdateWorshipServiceShouldReturnWorshipServiceId() throws Exception {
        final var expectedId = TestIdsFixture.FIXED_ID;
        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;

        when(updateWorshipServiceUseCase.execute(any()))
                .thenReturn(new UpdateWorshipServiceOutput(expectedId));

        final var aCommand = new UpdateWorshipServiceRequest(expectedDescription);

        final var request = put(ApiPathsFixture.WORSHIP_SERVICES_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(request);

        response.andExpect(status().isOk())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", equalTo(expectedId)));

        verify(updateWorshipServiceUseCase).execute(argThat(cmd ->
                Objects.equals(expectedId, cmd.id())
                        && Objects.equals(expectedDescription, cmd.description())));
    }

    @Test
    @DisplayName("Given a command with invalid id, when calls update worship service, should return not found exception")
    void testGivenACommandWithInvalidIdWhenCallsUpdateWorshipServiceShouldReturnNotFoundException() throws Exception {
        final var expectedId = TestIdsFixture.NOT_FOUND_ID;
        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage(TestIdsFixture.NOT_FOUND_ID);

        when(updateWorshipServiceUseCase.execute(any()))
                .thenThrow(NotFoundException.with(WorshipService.class, WorshipServiceID.from(expectedId)));

        final var aCommand = new UpdateWorshipServiceRequest(expectedDescription);

        final var request = put(ApiPathsFixture.WORSHIP_SERVICES_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(request);

        response.andExpect(status().isNotFound())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

        verify(updateWorshipServiceUseCase).execute(argThat(cmd ->
                Objects.equals(expectedId, cmd.id())
                        && Objects.equals(expectedDescription, cmd.description())));
    }

    @Test
    @DisplayName("Given an invalid description, when calls update worship service, should return notification")
    void testGivenAnInvalidDescriptionWhenCallsUpdateWorshipServiceShouldReturnNotification() throws Exception {
        final var expectedId = TestIdsFixture.FIXED_ID;
        final String expectedDescription = null;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;

        when(updateWorshipServiceUseCase.execute(any()))
                .thenThrow(new NotificationException(TestMessagesFixture.NOTIFICATION_ERROR,
                        Notification.create(new Error(expectedErrorMessage))));

        final var aCommand = new UpdateWorshipServiceRequest(expectedDescription);

        final var request = put(ApiPathsFixture.WORSHIP_SERVICES_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(aCommand));

        final var response = this.mvc.perform(request);

        response.andExpect(status().isUnprocessableEntity())
                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

        verify(updateWorshipServiceUseCase).execute(argThat(cmd ->
                Objects.equals(expectedId, cmd.id())
                        && Objects.equals(expectedDescription, cmd.description())));
    }

    @Test
    @DisplayName("Given a valid id, when calls delete worship service, should return no content")
    void testGivenAValidIdWhenCallsDeleteWorshipServiceShouldReturnNoContent() throws Exception {
        final var expectedId = TestIdsFixture.FIXED_ID;

        doNothing()
                .when(deleteWorshipServiceUseCase).execute(any());

        final var request = delete(ApiPathsFixture.WORSHIP_SERVICES_BY_ID, expectedId)
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(request);

        response.andExpect(status().isNoContent());

        verify(deleteWorshipServiceUseCase).execute(eq(expectedId));
    }

    @Test
    @DisplayName("Given valid params, when calls list worship services, should return worship services paginated")
    void testGivenValidParamsWhenCallsListWorshipServicesShouldReturnWorshipServicesPaginated() throws Exception {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "culto";
        final var expectedSort = "description";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;

        final var expectedItemsCount = 1;
        final var expectedTotal = 1;

        final var expectedItems = List.of(WorshipServiceOutput.from(aWorshipService));

        when(listWorshipServiceUseCase.execute(any()))
                .thenReturn(new Pagination<>(expectedPage, expectedPerPage, expectedTotal, expectedItems));

        final var request = get(ApiPathsFixture.WORSHIP_SERVICES)
                .queryParam("page", String.valueOf(expectedPage))
                .queryParam("perPage", String.valueOf(expectedPerPage))
                .queryParam("sort", expectedSort)
                .queryParam("dir", expectedDirection)
                .queryParam("search", expectedTerms)
                .accept(MediaType.APPLICATION_JSON);

        final var response = this.mvc.perform(request);

        response.andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(expectedPage)))
                .andExpect(jsonPath("$.per_page", equalTo(expectedPerPage)))
                .andExpect(jsonPath("$.total", equalTo((int) expectedTotal)))
                .andExpect(jsonPath("$.items", hasSize(expectedItemsCount)))
                .andExpect(jsonPath("$.items[0].id", equalTo(aWorshipService.getId().getValue())))
                .andExpect(jsonPath("$.items[0].description", equalTo(aWorshipService.getDescription())))
                .andExpect(jsonPath("$.items[0].active", equalTo(aWorshipService.isActive())))
                .andExpect(jsonPath("$.items[0].created_at").exists())
                .andExpect(jsonPath("$.items[0].updated_at").exists());

        verify(listWorshipServiceUseCase).execute(argThat(query ->
                Objects.equals(expectedPage, query.page())
                        && Objects.equals(expectedPerPage, query.perPage())
                        && Objects.equals(expectedDirection, query.direction())
                        && Objects.equals(expectedSort, query.sort())
                        && Objects.equals(expectedTerms, query.terms())));
    }
}
