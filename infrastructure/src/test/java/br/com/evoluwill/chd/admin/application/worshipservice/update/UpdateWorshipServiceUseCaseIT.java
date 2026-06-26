package br.com.evoluwill.chd.admin.application.worshipservice.update;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceCommand;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.update.UpdateWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;

@IntegrationTest
class UpdateWorshipServiceUseCaseIT {

    @MockitoSpyBean
    private UpdateWorshipServiceUseCase useCase;

    @MockitoSpyBean
    private WorshipServiceGateway worshipServiceGateway;

    @MockitoSpyBean
    private WorshipServiceRepository worshipServiceRepository;

    @Test
    @DisplayName("Given a valid command, when calls update worship service, should return worship service id")
    void testGivenAValidCommandWhenCallsUpdateWorshipServiceShouldReturnWorshipServiceId() {
        final var aWorshipService = worshipServiceGateway
                .create(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true));

        final var expectedId = aWorshipService.getId();
        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;

        final var aCommand = UpdateWorshipServiceCommand.with(expectedId.getValue(), expectedDescription);

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        final var actualWorshipService = worshipServiceRepository.findById(expectedId.getValue()).get();

        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertTrue(actualWorshipService.isActive());
        Assertions.assertEquals(aWorshipService.getCreatedAt(), actualWorshipService.getCreatedAt());
        Assertions.assertTrue(aWorshipService.getUpdatedAt().isBefore(actualWorshipService.getUpdatedAt()));
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given a command with invalid id, when calls update worship service, should return not found")
    void testGivenACommandWithInvalidIdWhenCallsUpdateWorshipServiceShouldReturnNotFound() {
        final var expectedId = TestIdsFixture.worshipServiceId();
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage();

        final var aCommand = UpdateWorshipServiceCommand.with(
                expectedId.getValue(),
                WorshipServiceFixture.ALT_DESCRIPTION);

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given an invalid description, when calls update worship service, should return notification exception")
    void testGivenAnInvalidDescriptionWhenCallsUpdateWorshipServiceShouldReturnNotificationException() {
        final var aWorshipService = worshipServiceGateway
                .create(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true));

        final var expectedId = aWorshipService.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;

        final var aCommand = UpdateWorshipServiceCommand.with(expectedId.getValue(), null);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }
}
