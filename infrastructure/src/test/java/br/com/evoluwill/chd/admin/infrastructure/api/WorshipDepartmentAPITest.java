package br.com.evoluwill.chd.admin.infrastructure.api;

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
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.GetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.ListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.WorshipDepartmentListOutput;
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
        void givenAValidCommand_whenCallsCreateWorshipDepartment_shouldReturnWorshipDepartmentId() throws Exception {
                final var expectedName = "Coral";
                final var expectedIsActive = true;
                final var expectedId = "123";

                final var aCommand = new CreateWorshipDepartmentRequest(expectedName, expectedIsActive);

                when(createWorshipDepartmentUseCase.execute(any()))
                                .thenReturn(CreateWorshipDepartmentOutput.from(expectedId));

                final var request = post("/worship-departments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isCreated())
                                .andExpect(header().string("Location", "/worship-departments/" + expectedId))
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.id", equalTo(expectedId)));

                verify(createWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        void givenAnInvalidName_whenCallsCreateWorshipDepartment_shouldReturnNotification() throws Exception {
                final String expectedName = null;
                final var expectedIsActive = true;
                final var expectedErrorMessage = "'name' should not be null";

                final var aCommand = new CreateWorshipDepartmentRequest(expectedName, expectedIsActive);

                when(createWorshipDepartmentUseCase.execute(any()))
                                .thenThrow(new NotificationException("Error",
                                                Notification.create(new Error(expectedErrorMessage))));

                final var request = post("/worship-departments")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(this.mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isUnprocessableEntity())
                                .andExpect(header().string("Location", nullValue()))
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.errors", hasSize(1)))
                                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

                verify(createWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        void givenAValidId_whenCallsGetWorshipDepartmentById_shouldReturnWorshipDepartment() throws Exception {
                final var expectedName = "Coral";
                final var expectedIsActive = false;

                final var worshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
                final var expectedId = worshipDepartment.getId().getValue();

                when(getWorshipDepartmentByIdUseCase.execute(any()))
                                .thenReturn(WorshipDepartmentOutput.from(worshipDepartment));

                final var request = get("/worship-departments/{id}", expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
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
        void givenAnInvalidId_whenCallsGetWorshipDepartmentById_shouldReturnNotFound() throws Exception {
                final var expectedErrorMessage = "WorshipDepartment with ID 123 was not found";
                final var expectedId = WorshipDepartmentID.from("123");

                when(getWorshipDepartmentByIdUseCase.execute(any()))
                                .thenThrow(NotFoundException.with(WorshipDepartment.class, expectedId));

                final var request = get("/worship-departments/{id}", expectedId.getValue())
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isNotFound())
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

                verify(getWorshipDepartmentByIdUseCase).execute(eq(expectedId.getValue()));
        }

        @Test
        void givenAValidCommand_whenCallsUpdateWorshipDepartment_shouldReturnWorshipDepartmentId() throws Exception {
                final var expectedId = "123";
                final var expectedName = "Coral";
                final var expectedIsActive = true;

                when(updateWorshipDepartmentUseCase.execute(any()))
                                .thenReturn(new UpdateWorshipDepartmentOutput(expectedId));

                final var aCommand = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

                final var request = put("/worship-departments/{id}", expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isOk())
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.id", equalTo(expectedId)));

                verify(updateWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedId, cmd.id())
                                && Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        void givenAnInvalidName_whenCallsUpdateWorshipDepartment_shouldReturnNotification() throws Exception {
                final var expectedId = "123";
                final String expectedName = null;
                final var expectedIsActive = true;
                final var expectedErrorMessage = "'name' should not be null";

                when(updateWorshipDepartmentUseCase.execute(any()))
                                .thenThrow(new NotificationException("Error",
                                                Notification.create(new Error(expectedErrorMessage))));

                final var aCommand = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

                final var request = put("/worship-departments/{id}", expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isUnprocessableEntity())
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.errors", hasSize(1)))
                                .andExpect(jsonPath("$.errors[0].message", equalTo(expectedErrorMessage)));

                verify(updateWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedId, cmd.id())
                                && Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        void givenACommandWithInvalidId_whenCallsUpdateWorshipDepartment_shouldReturnNotFoundException()
                        throws Exception {
                final var expectedId = "not-found";
                final var expectedName = "Coral";
                final var expectedIsActive = true;
                final var expectedErrorMessage = "WorshipDepartment with ID not-found was not found";

                when(updateWorshipDepartmentUseCase.execute(any()))
                                .thenThrow(NotFoundException.with(WorshipDepartment.class,
                                                WorshipDepartmentID.from(expectedId)));

                final var aCommand = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

                final var request = put("/worship-departments/{id}", expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(mapper.writeValueAsString(aCommand));

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isNotFound())
                                .andExpect(header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE))
                                .andExpect(jsonPath("$.message", equalTo(expectedErrorMessage)));

                verify(updateWorshipDepartmentUseCase).execute(argThat(cmd -> Objects.equals(expectedId, cmd.id())
                                && Objects.equals(expectedName, cmd.name())
                                && Objects.equals(expectedIsActive, cmd.isActive())));
        }

        @Test
        void givenAValidId_whenCallsDeleteWorshipDepartment_shouldReturnNoContent() throws Exception {
                final var expectedId = "123";

                doNothing()
                                .when(deleteWorshipDepartmentUseCase).execute(any());

                final var request = delete("/worship-departments/{id}", expectedId)
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request)
                                .andDo(print());

                response.andExpect(status().isNoContent());

                verify(deleteWorshipDepartmentUseCase).execute(eq(expectedId));
        }

        @Test
        void givenWhenCallsListWorshipDepartments_shouldReturnWorshipDepartments() throws Exception {
                final var worshipDepartment = WorshipDepartment.newWorshipDepartment("Coral", true);
                final var expectedItems = List.of(WorshipDepartmentListOutput.from(worshipDepartment));

                when(listWorshipDepartmentUseCase.execute(any()))
                                .thenReturn(expectedItems);

                final var request = get("/worship-departments")
                                .accept(MediaType.APPLICATION_JSON)
                                .contentType(MediaType.APPLICATION_JSON);

                final var response = this.mvc.perform(request)
                                .andDo(print());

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
