package br.com.evoluwill.chd.admin.application.worshipdepartment.retrieve.list;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.ListWorshipDepartmentUseCase;
import br.com.evoluwill.chd.admin.application.usecases.worshipdepartment.retrieve.list.WorshipDepartmentListOutput;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;

@IntegrationTest
class ListWorshipDepartmentUseCaseIT {

    @MockitoSpyBean
    private ListWorshipDepartmentUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    void givenAValidQuery_whenCallsListWorshipDepartment_shouldReturnWorshipDepartments() {
        final var worshipDepartments = List.of(
                WorshipDepartment.newWorshipDepartment("Coral", true),
                WorshipDepartment.newWorshipDepartment("Louvor", true));

        worshipDepartmentRepository.saveAllAndFlush(
                worshipDepartments.stream()
                        .map(WorshipDepartmentJpaEntity::from)
                        .toList());

        final var expectedItems = worshipDepartments.stream()
                .map(WorshipDepartmentListOutput::from)
                .toList();

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems.size(), actualOutput.size());
        Assertions.assertTrue(expectedItems.containsAll(actualOutput));
    }

    @Test
    void givenAValidQuery_whenCallsListWorshipDepartmentAndResultIsEmpty_shouldReturnEmptyList() {
        final var expectedItems = List.<WorshipDepartmentListOutput>of();

        final var actualOutput = useCase.execute(null);

        Assertions.assertEquals(expectedItems, actualOutput);
    }
}
