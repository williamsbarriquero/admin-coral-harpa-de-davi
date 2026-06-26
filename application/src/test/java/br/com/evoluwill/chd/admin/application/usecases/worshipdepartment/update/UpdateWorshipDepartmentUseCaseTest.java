package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.update;

import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;


class UpdateWorshipDepartmentUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultUpdateWorshipDepartmentUseCase useCase;

    @Mock
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipDepartmentGateway);
    }

    @Test
    @DisplayName("Given a valid command, when calls update worship department, should return worship department id")
    void testGivenAValidCommandWhenCallsUpdateWorshipDepartmentShouldReturnWorshipDepartmentId() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = WorshipDepartmentFixture.NAME_INFANTIL;
        final var expectedIsActive = true;

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        when(worshipDepartmentGateway.findById(any()))
                .thenReturn(Optional.of(WorshipDepartment.with(aWorshipDepartment)));

        when(worshipDepartmentGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(1)).update(argThat(anUpdatedWorshipDepartment ->
                Objects.equals(expectedId, anUpdatedWorshipDepartment.getId())
                        && Objects.equals(expectedName, anUpdatedWorshipDepartment.getName())
                        && Objects.equals(expectedIsActive, anUpdatedWorshipDepartment.isActive())
                        && Objects.equals(aWorshipDepartment.getCreatedAt(), anUpdatedWorshipDepartment.getCreatedAt())
                        && aWorshipDepartment.getUpdatedAt().isBefore(anUpdatedWorshipDepartment.getUpdatedAt())
                        && Objects.isNull(anUpdatedWorshipDepartment.getDeletedAt())));
    }

    @Test
    @DisplayName("Given a valid command with inactive worship department, when calls update worship department, should return worship department id")
    void testGivenAValidCommandWithInactiveWorshipDepartmentWhenCallsUpdateWorshipDepartmentShouldReturnWorshipDepartmentId() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var expectedId = aWorshipDepartment.getId();
        final var expectedName = WorshipDepartmentFixture.NAME_INFANTIL;
        final var expectedIsActive = false;

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive);

        when(worshipDepartmentGateway.findById(any()))
                .thenReturn(Optional.of(WorshipDepartment.with(aWorshipDepartment)));

        when(worshipDepartmentGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        Assertions.assertTrue(aWorshipDepartment.isActive());
        Assertions.assertNull(aWorshipDepartment.getDeletedAt());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        Mockito.verify(worshipDepartmentGateway, times(1)).update(argThat(anUpdatedWorshipDepartment ->
                Objects.equals(expectedIsActive, anUpdatedWorshipDepartment.isActive())
                        && Objects.nonNull(anUpdatedWorshipDepartment.getDeletedAt())));
    }

    @Test
    @DisplayName("Given an invalid name, when calls update worship department, should return notification exception")
    void testGivenAnInvalidNameWhenCallsUpdateWorshipDepartmentShouldReturnNotificationException() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var expectedId = aWorshipDepartment.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                null,
                true);

        when(worshipDepartmentGateway.findById(any()))
                .thenReturn(Optional.of(WorshipDepartment.with(aWorshipDepartment)));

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
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var expectedId = aWorshipDepartment.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                " ",
                true);

        when(worshipDepartmentGateway.findById(any()))
                .thenReturn(Optional.of(WorshipDepartment.with(aWorshipDepartment)));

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
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var expectedId = aWorshipDepartment.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                "a".repeat(51),
                true);

        when(worshipDepartmentGateway.findById(any()))
                .thenReturn(Optional.of(WorshipDepartment.with(aWorshipDepartment)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given a command with invalid id, when calls update worship department, should return not found")
    void testGivenACommandWithInvalidIdWhenCallsUpdateWorshipDepartmentShouldReturnNotFound() {
        final var expectedId = TestIdsFixture.worshipDepartmentId();
        final var expectedErrorMessage = TestMessagesFixture.worshipDepartmentNotFoundMessage();

        final var aCommand = UpdateWorshipDepartmentCommand.with(
                expectedId.getValue(),
                WorshipDepartmentFixture.NAME_LOUVOR,
                true);

        when(worshipDepartmentGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).update(any());
    }
}
