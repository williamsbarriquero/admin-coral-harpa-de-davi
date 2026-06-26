package br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.get;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

class GetWorshipServiceByIdUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultGetWorshipServiceByIdUseCase useCase;

    @Mock
    private WorshipServiceGateway worshipServiceGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipServiceGateway);
    }

    @Test
    @DisplayName("Given a valid id, when calls get worship service, should return worship service")
    void testGivenAValidIdWhenCallsGetWorshipServiceShouldReturnWorshipService() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var aWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);
        final var expectedId = aWorshipService.getId();

        when(worshipServiceGateway.findById(any()))
                .thenReturn(Optional.of(aWorshipService));

        final var actualOutput = useCase.execute(expectedId.getValue());

        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());
        Assertions.assertEquals(expectedDescription, actualOutput.description());
        Assertions.assertEquals(expectedIsActive, actualOutput.active());
        Assertions.assertEquals(aWorshipService.getCreatedAt(), actualOutput.createdAt());
        Assertions.assertEquals(aWorshipService.getUpdatedAt(), actualOutput.updatedAt());
        Assertions.assertEquals(aWorshipService.getDeletedAt(), actualOutput.deletedAt());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
    }

    @Test
    @DisplayName("Given a valid id, when calls get worship service and does not exists, should return not found")
    void testGivenAValidIdWhenCallsGetWorshipServiceAndDoesNotExistsShouldReturnNotFound() {
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage();
        final var expectedId = TestIdsFixture.worshipServiceId();

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
    }

    @Test
    @DisplayName("Given a valid id of an inactive worship service, when calls get worship service, should return not found")
    void testGivenAValidIdOfAnInactiveWorshipServiceWhenCallsGetWorshipServiceShouldReturnNotFound() {
        final var anInactiveWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false);
        final var expectedId = anInactiveWorshipService.getId();
        final var expectedErrorMessage = TestMessagesFixture.worshipServiceNotFoundMessage(expectedId.getValue());

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.of(anInactiveWorshipService));

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
    }
}
