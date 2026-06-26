package br.com.evoluwill.chd.admin.application.worshipdepartment.create;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create.CreateWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;

@IntegrationTest
class CreateWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private CreateWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    @DisplayName("Given a valid command, when calls create worship department, should return worship department id")
    void testGivenAValidCommandWhenCallsCreateWorshipDepartmentShouldReturnWorshipDepartmentId() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aCommand = CreateWorshipDepartmentCommand.with(expectedName, expectedIsActive);

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid command with inactive worship department, when calls create worship department, should return worship department id")
    void testGivenAValidCommandWithInactiveWorshipDepartmentWhenCallsCreateWorshipDepartmentShouldReturnWorshipDepartmentId() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = false;

        final var aCommand = CreateWorshipDepartmentCommand.with(expectedName, expectedIsActive);

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("Given a invalid empty name, when calls create worship department, should return domain exception")
    void testGivenAInvalidEmptyNameWhenCallsCreateWorshipDepartmentShouldReturnDomainException() {
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with(" ", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given a invalid null name, when calls create worship department, should return domain exception")
    void testGivenAInvalidNullNameWhenCallsCreateWorshipDepartmentShouldReturnDomainException() {
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with(null, true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given a invalid name shorter than minimum, when calls create worship department, should return domain exception")
    void testGivenAInvalidNameShorterThanMinimumWhenCallsCreateWorshipDepartmentShouldReturnDomainException() {
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with("ab", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given a invalid name longer than maximum, when calls create worship department, should return domain exception")
    void testGivenAInvalidNameLongerThanMaximumWhenCallsCreateWorshipDepartmentShouldReturnDomainException() {
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with("a".repeat(51), true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }
}
