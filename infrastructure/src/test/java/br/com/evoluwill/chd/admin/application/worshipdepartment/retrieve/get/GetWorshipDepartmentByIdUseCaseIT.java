package br.com.evoluwill.chd.admin.application.worshipdepartment.retrieve.get;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.GetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;

@IntegrationTest
class GetWorshipDepartmentByIdUseCaseIT {

    @MockitoSpyBean
    private GetWorshipDepartmentByIdUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Test
    @DisplayName("Given a valid id, when calls get worship department, should return worship department")
    void testGivenAValidIdWhenCallsGetWorshipDepartmentShouldReturnWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive));

        final var expectedId = aWorshipDepartment.getId();

        final var actualWorshipDepartment = useCase.execute(expectedId.getValue());

        Assertions.assertEquals(expectedId.getValue(), actualWorshipDepartment.id());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.name());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.createdAt());
        Assertions.assertEquals(aWorshipDepartment.getUpdatedAt(), actualWorshipDepartment.updatedAt());
        Assertions.assertEquals(aWorshipDepartment.getDeletedAt(), actualWorshipDepartment.deletedAt());
    }

    @Test
    @DisplayName("Given a valid id, when calls get worship department and does not exists, should return not found")
    void testGivenAValidIdWhenCallsGetWorshipDepartmentAndDoesNotExistsShouldReturnNotFound() {
        final var expectedErrorMessage = TestMessagesFixture.worshipDepartmentNotFoundMessage();

        final var expectedId = TestIdsFixture.worshipDepartmentId();

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }
}
