package br.com.evoluwill.chd.admin.application.worshipdepartment.retrieve.list;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.ListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.WorshipDepartmentOutput;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;

@IntegrationTest
class ListWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private ListWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    @DisplayName("Given a valid query, when calls list worship department, should return worship departments")
    void testGivenAValidQueryWhenCallsListWorshipDepartmentShouldReturnWorshipDepartments() {
        final var worshipDepartments = List.of(
                WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true),
                WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));

        worshipDepartmentRepository.saveAllAndFlush(
                worshipDepartments.stream()
                        .map(WorshipDepartmentJpaEntity::from)
                        .toList());

        final var expectedItems = worshipDepartments.stream()
                .map(WorshipDepartmentOutput::from)
                .toList();

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems.size(), actualOutput.size());
        Assertions.assertTrue(expectedItems.containsAll(actualOutput));
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship department and result is empty, should return empty list")
    void testGivenAValidQueryWhenCallsListWorshipDepartmentAndResultIsEmptyShouldReturnEmptyList() {
        final var expectedItems = List.<WorshipDepartmentOutput>of();

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems, actualOutput);
    }
}
