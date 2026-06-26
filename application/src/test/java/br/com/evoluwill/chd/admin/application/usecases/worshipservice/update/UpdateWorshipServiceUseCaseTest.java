package br.com.evoluwill.chd.admin.application.usecases.worshipservice.update;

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
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

class UpdateWorshipServiceUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultUpdateWorshipServiceUseCase useCase;

    @Mock
    private WorshipServiceGateway worshipServiceGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipServiceGateway);
    }

    @Test
    @DisplayName("Given a valid command, when calls update worship service, should return worship service id")
    void testGivenAValidCommandWhenCallsUpdateWorshipServiceShouldReturnWorshipServiceId() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var expectedId = aWorshipService.getId();
        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;

        final var aCommand = UpdateWorshipServiceCommand.with(expectedId.getValue(), expectedDescription);

        when(worshipServiceGateway.findById(any()))
                .thenReturn(Optional.of(WorshipService.with(aWorshipService)));

        when(worshipServiceGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(1)).update(argThat(anUpdated ->
                Objects.equals(expectedId, anUpdated.getId())
                        && Objects.equals(expectedDescription, anUpdated.getDescription())
                        && Objects.equals(aWorshipService.getCreatedAt(), anUpdated.getCreatedAt())
                        && aWorshipService.getUpdatedAt().isBefore(anUpdated.getUpdatedAt())
                        && Objects.isNull(anUpdated.getDeletedAt())));
    }

    @Test
    @DisplayName("Given an invalid null description, when calls update worship service, should return notification exception")
    void testGivenAnInvalidNullDescriptionWhenCallsUpdateWorshipServiceShouldReturnNotificationException() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var expectedId = aWorshipService.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;

        final var aCommand = UpdateWorshipServiceCommand.with(expectedId.getValue(), null);

        when(worshipServiceGateway.findById(any()))
                .thenReturn(Optional.of(WorshipService.with(aWorshipService)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given an invalid empty description, when calls update worship service, should return notification exception")
    void testGivenAnInvalidEmptyDescriptionWhenCallsUpdateWorshipServiceShouldReturnNotificationException() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var expectedId = aWorshipService.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_EMPTY;

        final var aCommand = UpdateWorshipServiceCommand.with(expectedId.getValue(), " ");

        when(worshipServiceGateway.findById(any()))
                .thenReturn(Optional.of(WorshipService.with(aWorshipService)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given an invalid description longer than maximum, when calls update worship service, should return notification exception")
    void testGivenAnInvalidDescriptionLongerThanMaximumWhenCallsUpdateWorshipServiceShouldReturnNotificationException() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var expectedId = aWorshipService.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_LENGTH;

        final var aCommand = UpdateWorshipServiceCommand.with(expectedId.getValue(), "a".repeat(51));

        when(worshipServiceGateway.findById(any()))
                .thenReturn(Optional.of(WorshipService.with(aWorshipService)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given a command with invalid id, when calls update worship service, should return not found")
    void testGivenACommandWithInvalidIdWhenCallsUpdateWorshipServiceShouldReturnNotFound() {
        final var expectedId = TestIdsFixture.worshipServiceId();
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage();

        final var aCommand = UpdateWorshipServiceCommand.with(
                expectedId.getValue(),
                WorshipServiceFixture.ALT_DESCRIPTION);

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given a command for an inactive worship service, when calls update worship service, should return not found")
    void testGivenACommandForAnInactiveWorshipServiceWhenCallsUpdateWorshipServiceShouldReturnNotFound() {
        final var anInactiveWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false);

        final var expectedId = anInactiveWorshipService.getId();
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage(expectedId.getValue());

        final var aCommand = UpdateWorshipServiceCommand.with(
                expectedId.getValue(),
                WorshipServiceFixture.ALT_DESCRIPTION);

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.of(WorshipService.with(anInactiveWorshipService)));

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }
}
