package br.com.evoluwill.chd.admin.application.worshipdepartment.delete;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;

@IntegrationTest
class DeleteWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private DeleteWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    void givenAValidWorshipDepartmentId_whenCallsDeleteWorshipDepartment_shouldDeleteWorshipDepartment() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var expectedId = aWorshipDepartment.getId();

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(0, worshipDepartmentRepository.count());
        Assertions.assertFalse(worshipDepartmentRepository.existsById(expectedId.getValue()));
    }

    @Test
    void givenAnInvalidWorshipDepartmentId_whenCallsDeleteWorshipDepartment_shouldBeOk() {
        worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var expectedId = WorshipDepartmentID.from("123");

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(1, worshipDepartmentRepository.count());
    }
}
