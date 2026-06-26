package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;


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
    @DisplayName("Given a valid query, when calls list worship department, should return worship departments")
    void testGivenAValidQueryWhenCallsListWorshipDepartmentShouldReturnWorshipDepartments() {
        final var worshipDepartments = List.of(
                WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true),
                WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_INFANTIL, true));

        final var expectedItems = worshipDepartments.stream()
                .map(WorshipDepartmentOutput::from)
                .toList();

        when(worshipDepartmentGateway.findAll())
                .thenReturn(worshipDepartments);

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems, actualOutput);

        Mockito.verify(worshipDepartmentGateway, times(1)).findAll();
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship department and result is empty, should return worship departments")
    void testGivenAValidQueryWhenCallsListWorshipDepartmentAndResultIsEmptyShouldReturnWorshipDepartments() {
        final var worshipDepartments = List.<WorshipDepartment>of();
        final var expectedItems = List.<WorshipDepartmentOutput>of();

        when(worshipDepartmentGateway.findAll())
                .thenReturn(worshipDepartments);

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems, actualOutput);

        Mockito.verify(worshipDepartmentGateway, times(1)).findAll();
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship department and gateway throws random error, should return exception")
    void testGivenAValidQueryWhenCallsListWorshipDepartmentAndGatewayThrowsRandomErrorShouldReturnException() {
        final var expectedErrorMessage = TestMessagesFixture.GATEWAY_ERROR;

        when(worshipDepartmentGateway.findAll())
                .thenThrow(new IllegalStateException(expectedErrorMessage));

        final var actualOutput = Assertions.assertThrows(
                IllegalStateException.class,
                () -> useCase.execute(null));

        Assertions.assertEquals(expectedErrorMessage, actualOutput.getMessage());

        Mockito.verify(worshipDepartmentGateway, times(1)).findAll();
    }
}
