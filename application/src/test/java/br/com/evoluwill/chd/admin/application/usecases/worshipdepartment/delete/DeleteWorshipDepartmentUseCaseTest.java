package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;


class DeleteWorshipDepartmentUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultDeleteWorshipDepartmentUseCase useCase;

    @Mock
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipDepartmentGateway);
    }

    @Test
    @DisplayName("Given a valid worship department id, when calls delete worship department, should delete worship department")
    void testGivenAValidWorshipDepartmentIdWhenCallsDeleteWorshipDepartmentShouldDeleteWorshipDepartment() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true);
        final var expectedId = aWorshipDepartment.getId();

        doNothing()
                .when(worshipDepartmentGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipDepartmentGateway, times(1)).deleteById(expectedId);
    }

    @Test
    @DisplayName("Given an invalid worship department id, when calls delete worship department, should be ok")
    void testGivenAnInvalidWorshipDepartmentIdWhenCallsDeleteWorshipDepartmentShouldBeOk() {
        final var expectedId = TestIdsFixture.worshipDepartmentId();

        doNothing()
                .when(worshipDepartmentGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipDepartmentGateway, times(1)).deleteById(expectedId);
    }

    @Test
    @DisplayName("Given a valid worship department id, when calls delete worship department and gateway throws unexpected error, should receive exception")
    void testGivenAValidWorshipDepartmentIdWhenCallsDeleteWorshipDepartmentAndGatewayThrowsUnexpectedErrorShouldReceiveException() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true);
        final var expectedId = aWorshipDepartment.getId();
        final var expectedErrorMessage = TestMessagesFixture.GATEWAY_ERROR;

        doThrow(new IllegalStateException(TestMessagesFixture.GATEWAY_ERROR))
                .when(worshipDepartmentGateway).deleteById(any());

        final var actualException = Assertions.assertThrows(IllegalStateException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
        Mockito.verify(worshipDepartmentGateway, times(1)).deleteById(expectedId);
    }
}
