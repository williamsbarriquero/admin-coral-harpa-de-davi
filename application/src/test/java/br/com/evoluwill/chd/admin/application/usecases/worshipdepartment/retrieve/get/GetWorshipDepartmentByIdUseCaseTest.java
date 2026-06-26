package br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get;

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
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;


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
    @DisplayName("Given a valid id, when calls get worship department, should return worship department")
    void testGivenAValidIdWhenCallsGetWorshipDepartmentShouldReturnWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME_LOUVOR;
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
    @DisplayName("Given a valid id, when calls get worship department and does not exists, should return not found")
    void testGivenAValidIdWhenCallsGetWorshipDepartmentAndDoesNotExistsShouldReturnNotFound() {
        final var expectedErrorMessage = TestMessagesFixture.worshipDepartmentNotFoundMessage();
        final var expectedId = TestIdsFixture.worshipDepartmentId();

        when(worshipDepartmentGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }
}
