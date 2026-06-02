package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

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
    void givenAValidWorshipDepartmentId_whenCallsDeleteWorshipDepartment_shouldDeleteWorshipDepartment() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("Louvor", true);
        final var expectedId = aWorshipDepartment.getId();

        doNothing()
                .when(worshipDepartmentGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipDepartmentGateway, times(1)).deleteById(expectedId);
    }

    @Test
    void givenAnInvalidWorshipDepartmentId_whenCallsDeleteWorshipDepartment_shouldBeOk() {
        final var expectedId = WorshipDepartmentID.from("123");

        doNothing()
                .when(worshipDepartmentGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(worshipDepartmentGateway, times(1)).deleteById(expectedId);
    }

    @Test
    void givenAValidWorshipDepartmentId_whenCallsDeleteWorshipDepartmentAndGatewayThrowsUnexpectedError_shouldReceiveException() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("Louvor", true);
        final var expectedId = aWorshipDepartment.getId();
        final var expectedErrorMessage = "Gateway error";

        doThrow(new IllegalStateException("Gateway error"))
                .when(worshipDepartmentGateway).deleteById(any());

        final var actualException = Assertions.assertThrows(IllegalStateException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
        Mockito.verify(worshipDepartmentGateway, times(1)).deleteById(expectedId);
    }
}
