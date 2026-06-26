package br.com.evoluwill.chd.admin.application.worshipservice.retrieve.get;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get.GetWorshipServiceByIdUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

@IntegrationTest
class GetWorshipServiceByIdUseCaseIT {

    @MockitoSpyBean
    private GetWorshipServiceByIdUseCase useCase;

    @MockitoSpyBean
    private WorshipServiceGateway worshipServiceGateway;

    @Test
    @DisplayName("Given a valid id, when calls get worship service, should return worship service")
    void testGivenAValidIdWhenCallsGetWorshipServiceShouldReturnWorshipService() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var aWorshipService = worshipServiceGateway
                .create(WorshipService.newWorshipService(expectedDescription, expectedIsActive));

        final var expectedId = aWorshipService.getId();

        final var actualWorshipService = useCase.execute(expectedId.getValue());

        Assertions.assertEquals(expectedId.getValue(), actualWorshipService.id());
        Assertions.assertEquals(expectedDescription, actualWorshipService.description());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.active());
        Assertions.assertEquals(aWorshipService.getCreatedAt(), actualWorshipService.createdAt());
        Assertions.assertEquals(aWorshipService.getUpdatedAt(), actualWorshipService.updatedAt());
        Assertions.assertEquals(aWorshipService.getDeletedAt(), actualWorshipService.deletedAt());
    }

    @Test
    @DisplayName("Given a valid id, when calls get worship service and does not exists, should return not found")
    void testGivenAValidIdWhenCallsGetWorshipServiceAndDoesNotExistsShouldReturnNotFound() {
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage();
        final var expectedId = TestIdsFixture.worshipServiceId();

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }

    @Test
    @DisplayName("Given a valid id of an inactive worship service, when calls get worship service, should return not found")
    void testGivenAValidIdOfAnInactiveWorshipServiceWhenCallsGetWorshipServiceShouldReturnNotFound() {
        final var anInactiveWorshipService = worshipServiceGateway
                .create(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false));

        final var expectedId = anInactiveWorshipService.getId();
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage(expectedId.getValue());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }
}
