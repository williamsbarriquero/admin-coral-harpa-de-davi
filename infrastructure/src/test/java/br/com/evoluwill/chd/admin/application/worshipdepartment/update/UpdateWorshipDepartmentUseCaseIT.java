package br.com.evoluwill.chd.admin.application.worshipdepartment.update;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update.UpdateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;

@IntegrationTest
class UpdateWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private UpdateWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    void givenAValidCommand_whenCallsUpdateWorshipDepartment_shouldReturnWorshipDepartmentId() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Cor", true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = "Coral";
        final var expectedIsActive = true;

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(
                aWorshipDepartment.getUpdatedAt().isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAValidCommandWithInactiveWorshipDepartment_whenCallsUpdateWorshipDepartment_shouldReturnWorshipDepartmentId() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = "Coral";
        final var expectedIsActive = false;

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        Assertions.assertTrue(aWorshipDepartment.isActive());
        Assertions.assertNull(aWorshipDepartment.getDeletedAt());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(
                aWorshipDepartment.getUpdatedAt().isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAnInvalidName_whenCallsUpdateWorshipDepartment_shouldReturnNotificationException() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var expectedId = aWorshipDepartment.getId();
        final String expectedName = null;
        final var expectedIsActive = true;

        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).update(any());
    }

    @Test
    void givenAnInvalidEmptyName_whenCallsUpdateWorshipDepartment_shouldReturnNotificationException() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = " ";
        final var expectedIsActive = true;

        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be empty";

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).update(any());
    }

    @Test
    void givenAnInvalidNameLongerThanMaximum_whenCallsUpdateWorshipDepartment_shouldReturnNotificationException() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = "a".repeat(51);
        final var expectedIsActive = true;

        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).update(any());
    }
}
