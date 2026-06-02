package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.create;

import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;

class CreateWorshipDepartmentUseCaseTest extends UseCaseTest {

    private static final String VALID_NAME = "Louvor";

    @InjectMocks
    private DefaultCreateWorshipDepartmentUseCase useCase;

    @Mock
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipDepartmentGateway);
    }

    @Test
    void givenAValidCommand_whenCallsCreateWorshipDepartment_shouldReturnWorshipDepartmentId() {
        final var expectedName = VALID_NAME;
        final var expectedIsActive = true;

        final var aCommand = CreateWorshipDepartmentCommand.with(expectedName, expectedIsActive);

        when(worshipDepartmentGateway.create(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        Mockito.verify(worshipDepartmentGateway, times(1)).create(argThat(aWorshipDepartment ->
                Objects.equals(expectedName, aWorshipDepartment.getName())
                        && Objects.equals(expectedIsActive, aWorshipDepartment.isActive())
                        && Objects.nonNull(aWorshipDepartment.getId())
                        && Objects.nonNull(aWorshipDepartment.getCreatedAt())
                        && Objects.nonNull(aWorshipDepartment.getUpdatedAt())
                        && Objects.isNull(aWorshipDepartment.getDeletedAt())));
    }

    @Test
    void givenAValidCommandWithInactiveWorshipDepartment_whenCallsCreateWorshipDepartment_shouldReturnWorshipDepartmentId() {
        final var expectedName = VALID_NAME;
        final var expectedIsActive = false;

        final var aCommand = CreateWorshipDepartmentCommand.with(expectedName, expectedIsActive);

        when(worshipDepartmentGateway.create(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        Mockito.verify(worshipDepartmentGateway, times(1)).create(argThat(aWorshipDepartment ->
                Objects.equals(expectedIsActive, aWorshipDepartment.isActive())
                        && Objects.nonNull(aWorshipDepartment.getDeletedAt())));
    }

    @Test
    void givenAnInvalidEmptyName_whenCallsCreateWorshipDepartment_shouldReturnDomainException() {
        final var expectedErrorMessage = "'name' should not be empty";
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with(" ", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }

    @Test
    void givenAnInvalidNameShorterThanMinimum_whenCallsCreateWorshipDepartment_shouldReturnDomainException() {
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with("ab", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }

    @Test
    void givenAnInvalidNameLongerThanMaximum_whenCallsCreateWorshipDepartment_shouldReturnDomainException() {
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with("a".repeat(51), true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }

    @Test
    void givenAnInvalidNullName_whenCallsCreateWorshipDepartment_shouldReturnDomainException() {
        final var expectedErrorMessage = "'name' should not be null";
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipDepartmentCommand.with(null, true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).create(any());
    }
}
