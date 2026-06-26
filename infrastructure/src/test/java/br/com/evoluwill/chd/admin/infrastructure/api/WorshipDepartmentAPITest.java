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
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.GetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.ListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.validation.Error;
import br.com.evoluwill.chd.admin.domain.validation.handler.Notification;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.api.controllers.WorshipDepartmentController;
import br.com.evoluwill.chd.admin.infrastructure.api.exceptionhandler.GlobalExceptionHandler;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.CreateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.UpdateWorshipDepartmentRequest;
import tools.jackson.databind.ObjectMapper;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.infrastructure.fixture.ApiPathsFixture;

@ControllerTest(controllers = WorshipDepartmentController.class)
@Import(GlobalExceptionHandler.class)
class WorshipDepartmentAPITest {

        @Autowired
        private MockMvc mvc;

        @Autowired
        private ObjectMapper mapper;

        @MockitoBean
        private CreateWorshipDepartmentUseCase createWorshipDepartmentUseCase;

        @MockitoBean
        private GetWorshipDepartmentByIdUseCase getWorshipDepartmentByIdUseCase;

        @MockitoBean
        private UpdateWorshipDepartmentUseCase updateWorshipDepartmentUseCase;

        @MockitoBean
        private DeleteWorshipDepartmentUseCase deleteWorshipDepartmentUseCase;

        @MockitoBean
        private ListWorshipDepartmentUseCase listWorshipDepartmentUseCase;

        @Test
        @DisplayName("Given a valid command, when calls create worship department, should return worship department id")
        void testGivenAValidCommandWhenCallsCreateWorshipDepartmentShouldReturnWorshipDepartmentId() throws Exception {
                final var expectedName = WorshipDepartmentFixture.NAME_LOUVOR;
                final var expectedIsActive = true;
                final var expectedId = TestIdsFixture.FIXED_ID;

                final var aCommand = new CreateWorshipDepartmentRequest(expectedName, expectedIsActive);

                when(createWorshipDepartmentUseCase.execute(any()))
                                .thenReturn(CreateWorshipDepartmentOutput.from(expectedId));

                final var request = post(ApiPathsFixture.WORSHIP_DEPARTMENTS)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request);

                response.andExpect(status().isCreated())
                                .andExpect(header().string("Location", ApiPathsFixture.worshipDepartmentLocation(expectedId)))
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.id", equalTo(expectedId)));

                verify(createWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        @DisplayName("Given an invalid name, when calls create worship department, should return notification")
        void testGivenAnInvalidNameWhenCallsCreateWorshipDepartmentShouldReturnNotification() throws Exception {
                final String expectedName = null;
                final var expectedIsActive = true;
                final var expectedErrorMessage = ValidationFixture.NAME_NULL;

                final var aCommand = new CreateWorshipDepartmentRequest(expectedName, expectedIsActive);

                when(createWorshipDepartmentUseCase.execute(any()))
                                .thenThrow(new NotificationException(TestMessagesFixture.NOTIFICATION_ERROR,
                                                Notification.create(new Error(expectedErrorMessage))));

                final var request = post(ApiPathsFixture.WORSHIP_DEPARTMENTS)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request);

                response.andExpect(status().isUnprocessableEntity())
                                .andExpect(header().string("Location", nullValue()))
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.errors", hasSize(1)))
                                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

                verify(createWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        @DisplayName("Given a valid id, when calls get worship department by id, should return worship department")
        void testGivenAValidIdWhenCallsGetWorshipDepartmentByIdShouldReturnWorshipDepartment() throws Exception {
                final var expectedName = WorshipDepartmentFixture.NAME;
                final var expectedIsActive = false;

                final var worshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
                final var expectedId = worshipDepartment.getId().getValue();

                when(getWorshipDepartmentByIdUseCase.execute(any()))
                                .thenReturn(WorshipDepartmentOutput.from(worshipDepartment));

                final var request = get(ApiPathsFixture.WORSHIP_DEPARTMENTS_BY_ID, expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request);

                response.andExpect(status().isOk())
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.id", equalTo(expectedId)))
                                .andExpect(jsonPath("$.name", equalTo(expectedName)))
                                .andExpect(jsonPath("$.active", equalTo(expectedIsActive)))
                                .andExpect(jsonPath("$.created_at",
                                                equalTo(worshipDepartment.getCreatedAt().toString())))
                                .andExpect(jsonPath("$.updated_at",
                                                equalTo(worshipDepartment.getUpdatedAt().toString())))
                                .andExpect(jsonPath("$.deleted_at").exists());

                verify(getWorshipDepartmentByIdUseCase).execute(eq(expectedId));
        }

        @Test
        @DisplayName("Given an invalid id, when calls get worship department by id, should return not found")
        void testGivenAnInvalidIdWhenCallsGetWorshipDepartmentByIdShouldReturnNotFound() throws Exception {
                final var expectedErrorMessage = TestMessagesFixture.worshipDepartmentNotFoundMessage();
                final var expectedId = TestIdsFixture.worshipDepartmentId();

                when(getWorshipDepartmentByIdUseCase.execute(any()))
                                .thenThrow(NotFoundException.with(WorshipDepartment.class, expectedId));

                final var request = get(ApiPathsFixture.WORSHIP_DEPARTMENTS_BY_ID, expectedId.getValue())
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request);

                response.andExpect(status().isNotFound())
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

                verify(getWorshipDepartmentByIdUseCase).execute(eq(expectedId.getValue()));
        }

        @Test
        @DisplayName("Given a valid command, when calls update worship department, should return worship department id")
        void testGivenAValidCommandWhenCallsUpdateWorshipDepartmentShouldReturnWorshipDepartmentId() throws Exception {
                final var expectedId = TestIdsFixture.FIXED_ID;
                final var expectedName = WorshipDepartmentFixture.NAME;
                final var expectedIsActive = true;

                when(updateWorshipDepartmentUseCase.execute(any()))
                                .thenReturn(new UpdateWorshipDepartmentOutput(expectedId));

                final var aCommand = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

                final var request = put(ApiPathsFixture.WORSHIP_DEPARTMENTS_BY_ID, expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request);

                response.andExpect(status().isOk())
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.id", equalTo(expectedId)));

                verify(updateWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedId, cmd.id())
                                && Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        @DisplayName("Given an invalid name, when calls update worship department, should return notification")
        void testGivenAnInvalidNameWhenCallsUpdateWorshipDepartmentShouldReturnNotification() throws Exception {
                final var expectedId = TestIdsFixture.FIXED_ID;
                final String expectedName = null;
                final var expectedIsActive = true;
                final var expectedErrorMessage = ValidationFixture.NAME_NULL;

                when(updateWorshipDepartmentUseCase.execute(any()))
                                .thenThrow(new NotificationException(TestMessagesFixture.NOTIFICATION_ERROR,
                                                Notification.create(new Error(expectedErrorMessage))));

                final var aCommand = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

                final var request = put(ApiPathsFixture.WORSHIP_DEPARTMENTS_BY_ID, expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request);

                response.andExpect(status().isUnprocessableEntity())
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.errors", hasSize(1)))
                                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

                verify(updateWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedId, cmd.id())
                                && Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        @DisplayName("Given a command with invalid id, when calls update worship department, should return not found exception")
        void testGivenACommandWithInvalidIdWhenCallsUpdateWorshipDepartmentShouldReturnNotFoundException()
                        throws Exception {
                final var expectedId = TestIdsFixture.NOT_FOUND_ID;
                final var expectedName = WorshipDepartmentFixture.NAME;
                final var expectedIsActive = true;
                final var expectedErrorMessage = TestMessagesFixture.worshipDepartmentNotFoundMessage(TestIdsFixture.NOT_FOUND_ID);

                when(updateWorshipDepartmentUseCase.execute(any()))
                                .thenThrow(NotFoundException.with(WorshipDepartment.class,
                                                WorshipDepartmentID.from(expectedId)));

                final var aCommand = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

                final var request = put(ApiPathsFixture.WORSHIP_DEPARTMENTS_BY_ID, expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request);

                response.andExpect(status().isNotFound())
                                .andExpect(header().string(ApiPathsFixture.HEADER_CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

                verify(updateWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedId, cmd.id())
                                && Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        @DisplayName("Given a valid id, when calls delete worship department, should return no content")
        void testGivenAValidIdWhenCallsDeleteWorshipDepartmentShouldReturnNoContent() throws Exception {
                final var expectedId = TestIdsFixture.FIXED_ID;

                doNothing()
                                .when(deleteWorshipDepartmentUseCase).execute(any());

                final var request = delete(ApiPathsFixture.WORSHIP_DEPARTMENTS_BY_ID, expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request);

                response.andExpect(status().isNoContent());

                verify(deleteWorshipDepartmentUseCase).execute(eq(expectedId));
        }

        @Test
        @DisplayName("Given when calls list worship departments, should return worship departments")
        void testGivenWhenCallsListWorshipDepartmentsShouldReturnWorshipDepartments() throws Exception {
                final var worshipDepartment = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true);
                final var expectedItems = List.of(WorshipDepartmentOutput.from(worshipDepartment));

                when(listWorshipDepartmentUseCase.execute(any()))
                                .thenReturn(expectedItems);

                final var request = get(ApiPathsFixture.WORSHIP_DEPARTMENTS)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request);

                response.andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(1)))
                                .andExpect(jsonPath("$[0].id", equalTo(worshipDepartment.getId().getValue())))
                                .andExpect(jsonPath("$[0].name", equalTo(worshipDepartment.getName())))
                                .andExpect(jsonPath("$[0].active", equalTo(worshipDepartment.isActive())))
                                .andExpect(jsonPath("$[0].created_at",
                                                equalTo(worshipDepartment.getCreatedAt().toString())))
                                .andExpect(jsonPath("$[0].updated_at",
                                                equalTo(worshipDepartment.getUpdatedAt().toString())))
                                .andExpect(jsonPath("$[0].deleted_at").doesNotExist());

                verify(listWorshipDepartmentUseCase).execute((Void) null);
        }
}
