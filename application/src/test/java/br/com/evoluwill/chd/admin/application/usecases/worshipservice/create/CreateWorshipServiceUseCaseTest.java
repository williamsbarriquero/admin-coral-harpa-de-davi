package br.com.evoluwill.chd.admin.application.usecases.worshipservice.create;

import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

class CreateWorshipServiceUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultCreateWorshipServiceUseCase useCase;

    @Mock
    private WorshipServiceGateway worshipServiceGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipServiceGateway);
    }

    @Test
    @DisplayName("Given a valid command, when calls create worship service, should return worship service id")
    void testGivenAValidCommandWhenCallsCreateWorshipServiceShouldReturnWorshipServiceId() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var aCommand = CreateWorshipServiceCommand.with(expectedDescription, expectedIsActive);

        when(worshipServiceGateway.create(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        Mockito.verify(worshipServiceGateway, times(1)).create(argThat(aWorshipService ->
                Objects.equals(expectedDescription, aWorshipService.getDescription())
                        && Objects.equals(expectedIsActive, aWorshipService.isActive())
                        && Objects.nonNull(aWorshipService.getId())
                        && Objects.nonNull(aWorshipService.getCreatedAt())
                        && Objects.nonNull(aWorshipService.getUpdatedAt())
                        && Objects.isNull(aWorshipService.getDeletedAt())));
    }

    @Test
    @DisplayName("Given a valid command with inactive worship service, when calls create worship service, should set deleted at")
    void testGivenAValidCommandWithInactiveWorshipServiceWhenCallsCreateWorshipServiceShouldSetDeletedAt() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = false;

        final var aCommand = CreateWorshipServiceCommand.with(expectedDescription, expectedIsActive);

        when(worshipServiceGateway.create(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        Mockito.verify(worshipServiceGateway, times(1)).create(argThat(aWorshipService ->
                Objects.equals(expectedIsActive, aWorshipService.isActive())
                        && Objects.nonNull(aWorshipService.getDeletedAt())));
    }

    @Test
    @DisplayName("Given an invalid null description, when calls create worship service, should return domain exception")
    void testGivenAnInvalidNullDescriptionWhenCallsCreateWorshipServiceShouldReturnDomainException() {
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipServiceCommand.with(null, true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given an invalid empty description, when calls create worship service, should return domain exception")
    void testGivenAnInvalidEmptyDescriptionWhenCallsCreateWorshipServiceShouldReturnDomainException() {
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_EMPTY;
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipServiceCommand.with(" ", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given an invalid description shorter than minimum, when calls create worship service, should return domain exception")
    void testGivenAnInvalidDescriptionShorterThanMinimumWhenCallsCreateWorshipServiceShouldReturnDomainException() {
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_LENGTH;
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipServiceCommand.with("ab", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given an invalid description longer than maximum, when calls create worship service, should return domain exception")
    void testGivenAnInvalidDescriptionLongerThanMaximumWhenCallsCreateWorshipServiceShouldReturnDomainException() {
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_LENGTH;
        final var expectedErrorCount = 1;

        final var aCommand = CreateWorshipServiceCommand.with("a".repeat(51), true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(0)).create(any());
    }
}
