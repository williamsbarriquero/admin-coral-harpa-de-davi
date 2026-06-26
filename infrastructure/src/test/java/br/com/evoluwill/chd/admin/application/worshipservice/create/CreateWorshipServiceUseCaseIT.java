package br.com.evoluwill.chd.admin.application.worshipservice.create;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.create.CreateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;

@IntegrationTest
class CreateWorshipServiceUseCaseIT {

    @MockitoSpyBean
    private CreateWorshipServiceUseCase useCase;

    @MockitoSpyBean
    private WorshipServiceGateway worshipServiceGateway;

    @MockitoSpyBean
    private WorshipServiceRepository worshipServiceRepository;

    @Test
    @DisplayName("Given a valid command, when calls create worship service, should return worship service id")
    void testGivenAValidCommandWhenCallsCreateWorshipServiceShouldReturnWorshipServiceId() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var aCommand = CreateWorshipServiceCommand.with(expectedDescription, expectedIsActive);

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualWorshipService = worshipServiceRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getCreatedAt());
        Assertions.assertNotNull(actualWorshipService.getUpdatedAt());
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid command with inactive worship service, when calls create worship service, should set deleted at")
    void testGivenAValidCommandWithInactiveWorshipServiceWhenCallsCreateWorshipServiceShouldSetDeletedAt() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = false;

        final var aCommand = CreateWorshipServiceCommand.with(expectedDescription, expectedIsActive);

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualWorshipService = worshipServiceRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given a invalid empty description, when calls create worship service, should return domain exception")
    void testGivenAInvalidEmptyDescriptionWhenCallsCreateWorshipServiceShouldReturnDomainException() {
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
    @DisplayName("Given a invalid null description, when calls create worship service, should return domain exception")
    void testGivenAInvalidNullDescriptionWhenCallsCreateWorshipServiceShouldReturnDomainException() {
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
    @DisplayName("Given a invalid description shorter than minimum, when calls create worship service, should return domain exception")
    void testGivenAInvalidDescriptionShorterThanMinimumWhenCallsCreateWorshipServiceShouldReturnDomainException() {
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
    @DisplayName("Given a invalid description longer than maximum, when calls create worship service, should return domain exception")
    void testGivenAInvalidDescriptionLongerThanMaximumWhenCallsCreateWorshipServiceShouldReturnDomainException() {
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
