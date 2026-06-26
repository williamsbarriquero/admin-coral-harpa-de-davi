package br.com.evoluwill.chd.admin.application.worshipdepartment.update;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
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
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;

@IntegrationTest
class UpdateWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private UpdateWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    @DisplayName("Given a valid command, when calls update worship department, should return worship department id")
    void testGivenAValidCommandWhenCallsUpdateWorshipDepartmentShouldReturnWorshipDepartmentId() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Cor", true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = WorshipDepartmentFixture.NAME;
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
    @DisplayName("Given a valid command with inactive worship department, when calls update worship department, should return worship department id")
    void testGivenAValidCommandWithInactiveWorshipDepartmentWhenCallsUpdateWorshipDepartmentShouldReturnWorshipDepartmentId() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = WorshipDepartmentFixture.NAME;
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
    @DisplayName("Given an invalid name, when calls update worship department, should return notification exception")
    void testGivenAnInvalidNameWhenCallsUpdateWorshipDepartmentShouldReturnNotificationException() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedId = aWorshipDepartment.getId();
        final String expectedName = null;
        final var expectedIsActive = true;

        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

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
    @DisplayName("Given an invalid empty name, when calls update worship department, should return notification exception")
    void testGivenAnInvalidEmptyNameWhenCallsUpdateWorshipDepartmentShouldReturnNotificationException() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = " ";
        final var expectedIsActive = true;

        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;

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
    @DisplayName("Given an invalid name longer than maximum, when calls update worship department, should return notification exception")
    void testGivenAnInvalidNameLongerThanMaximumWhenCallsUpdateWorshipDepartmentShouldReturnNotificationException() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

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
