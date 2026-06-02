package br.com.evoluwill.chd.admin.application.worshipdepartment.retrieve.get;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.get.GetWorshipDepartmentByIdUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

@IntegrationTest
class GetWorshipDepartmentByIdUseCaseIT {

    @MockitoSpyBean
    private GetWorshipDepartmentByIdUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Test
    void givenAValidId_whenCallsGetWorshipDepartment_shouldReturnWorshipDepartment() {
        final var expectedName = "Coral";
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
    void givenAValidId_whenCallsGetWorshipDepartmentAndDoesNotExists_shouldReturnNotFound() {
        final var expectedErrorMessage = "WorshipDepartment with ID 123 was not found";

        final var expectedId = WorshipDepartmentID.from("123");

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }
}
