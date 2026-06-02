package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;

class ListWorshipDepartmentUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultListWorshipDepartmentUseCase useCase;

    @Mock
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipDepartmentGateway);
    }

    @Test
    void givenAValidQuery_whenCallsListWorshipDepartment_shouldReturnWorshipDepartments() {
        final var worshipDepartments = List.of(
                WorshipDepartment.newWorshipDepartment("Louvor", true),
                WorshipDepartment.newWorshipDepartment("Infantil", true));

        final var expectedItems = worshipDepartments.stream()
                .map(WorshipDepartmentListOutput::from)
                .toList();

        when(worshipDepartmentGateway.findAll())
                .thenReturn(worshipDepartments);

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems, actualOutput);

        Mockito.verify(worshipDepartmentGateway, times(1)).findAll();
    }

    @Test
    void givenAValidQuery_whenCallsListWorshipDepartmentAndResultIsEmpty_shouldReturnWorshipDepartments() {
        final var worshipDepartments = List.<WorshipDepartment>of();
        final var expectedItems = List.<WorshipDepartmentListOutput>of();

        when(worshipDepartmentGateway.findAll())
                .thenReturn(worshipDepartments);

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems, actualOutput);

        Mockito.verify(worshipDepartmentGateway, times(1)).findAll();
    }

    @Test
    void givenAValidQuery_whenCallsListWorshipDepartmentAndGatewayThrowsRandomError_shouldReturnException() {
        final var expectedErrorMessage = "Gateway error";

        when(worshipDepartmentGateway.findAll())
                .thenThrow(new IllegalStateException(expectedErrorMessage));

        final var actualOutput = Assertions.assertThrows(
                IllegalStateException.class,
                () -> useCase.execute(null));

        Assertions.assertEquals(expectedErrorMessage, actualOutput.getMessage());

        Mockito.verify(worshipDepartmentGateway, times(1)).findAll();
    }
}
