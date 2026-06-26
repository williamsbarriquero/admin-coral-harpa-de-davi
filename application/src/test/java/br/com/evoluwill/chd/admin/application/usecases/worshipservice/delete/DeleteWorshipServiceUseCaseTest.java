package br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete;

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
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

class DeleteWorshipServiceUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultDeleteWorshipServiceUseCase useCase;

    @Mock
    private WorshipServiceGateway worshipServiceGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipServiceGateway);
    }

    @Test
    @DisplayName("Given a valid active worship service id, when calls delete worship service, should soft delete it")
    void testGivenAValidActiveWorshipServiceIdWhenCallsDeleteWorshipServiceShouldSoftDeleteIt() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);
        final var expectedId = aWorshipService.getId();

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.of(WorshipService.with(aWorshipService)));

        when(worshipServiceGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(1)).update(argThat(aDeleted ->
                Objects.equals(expectedId, aDeleted.getId())
                        && !aDeleted.isActive()
                        && Objects.nonNull(aDeleted.getDeletedAt())));
    }

    @Test
    @DisplayName("Given an invalid worship service id, when calls delete worship service, should be idempotent")
    void testGivenAnInvalidWorshipServiceIdWhenCallsDeleteWorshipServiceShouldBeIdempotent() {
        final var expectedId = TestIdsFixture.worshipServiceId();

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given an already inactive worship service id, when calls delete worship service, should not update again")
    void testGivenAnAlreadyInactiveWorshipServiceIdWhenCallsDeleteWorshipServiceShouldNotUpdateAgain() {
        final var anInactiveWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false);
        final var expectedId = anInactiveWorshipService.getId();

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenReturn(Optional.of(WorshipService.with(anInactiveWorshipService)));

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given a valid worship service id, when calls delete and gateway throws unexpected error, should receive exception")
    void testGivenAValidWorshipServiceIdWhenCallsDeleteAndGatewayThrowsUnexpectedErrorShouldReceiveException() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);
        final var expectedId = aWorshipService.getId();
        final var expectedErrorMessage = TestMessagesFixture.GATEWAY_ERROR;

        when(worshipServiceGateway.findById(eq(expectedId)))
                .thenThrow(new IllegalStateException(expectedErrorMessage));

        final var actualException = Assertions.assertThrows(IllegalStateException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(worshipServiceGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipServiceGateway, times(0)).update(any());
    }
}
