package br.com.evoluwill.chd.admin.application.worshipdepartment.delete;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.delete.DeleteWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;

@IntegrationTest
class DeleteWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private DeleteWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    @DisplayName("Given a valid worship department id, when calls delete worship department, should delete worship department")
    void testGivenAValidWorshipDepartmentIdWhenCallsDeleteWorshipDepartmentShouldDeleteWorshipDepartment() {
        final var aWorshipDepartment = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedId = aWorshipDepartment.getId();

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(0, worshipDepartmentRepository.count());
        Assertions.assertFalse(worshipDepartmentRepository.existsById(expectedId.getValue()));
    }

    @Test
    @DisplayName("Given an invalid worship department id, when calls delete worship department, should be ok")
    void testGivenAnInvalidWorshipDepartmentIdWhenCallsDeleteWorshipDepartmentShouldBeOk() {
        worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedId = TestIdsFixture.worshipDepartmentId();

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(1, worshipDepartmentRepository.count());
    }
}
