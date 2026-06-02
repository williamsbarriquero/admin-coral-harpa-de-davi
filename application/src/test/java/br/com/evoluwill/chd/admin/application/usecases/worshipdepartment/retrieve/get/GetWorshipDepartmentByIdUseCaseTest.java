package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

class GetWorshipDepartmentByIdUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultGetWorshipDepartmentByIdUseCase useCase;

    @Mock
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipDepartmentGateway);
    }

    @Test
    void givenAValidId_whenCallsGetWorshipDepartment_shouldReturnWorshipDepartment() {
        final var expectedName = "Louvor";
        final var expectedIsActive = true;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        final var expectedId = aWorshipDepartment.getId();

        when(worshipDepartmentGateway.findById(any()))
                .thenReturn(Optional.of(aWorshipDepartment));

        final var actualWorshipDepartment = useCase.execute(expectedId.getValue());

        Assertions.assertEquals(expectedId.getValue(), actualWorshipDepartment.id());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.name());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.createdAt());
        Assertions.assertEquals(aWorshipDepartment.getUpdatedAt(), actualWorshipDepartment.updatedAt());
        Assertions.assertEquals(aWorshipDepartment.getDeletedAt(), actualWorshipDepartment.deletedAt());

        Mockito.verify(worshipDepartmentGateway, times(1)).findById(eq(expectedId));
    }

    @Test
    void givenAValidId_whenCallsGetWorshipDepartmentAndDoesNotExists_shouldReturnNotFound() {
        final var expectedErrorMessage = "WorshipDepartment with ID 123 was not found";
        final var expectedId = WorshipDepartmentID.from("123");

        when(worshipDepartmentGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }
}
