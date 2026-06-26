package br.com.evoluwill.chd.admin.application.worshipservice.retrieve.list;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list.ListWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;

@IntegrationTest
class ListWorshipServiceUseCaseIT {

    @MockitoSpyBean
    private ListWorshipServiceUseCase useCase;

    @MockitoSpyBean
    private WorshipServiceRepository worshipServiceRepository;

    @Test
    @DisplayName("Given a valid query, when calls list worship service, should return active worship services paginated")
    void testGivenAValidQueryWhenCallsListWorshipServiceShouldReturnActiveWorshipServicesPaginated() {
        worshipServiceRepository.saveAllAndFlush(List.of(
                WorshipServiceJpaEntity.from(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true)),
                WorshipServiceJpaEntity.from(WorshipService.newWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, true))));

        final var aQuery = new SearchQuery(0, 10, "", "description", "asc");

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(0, actualOutput.currentPage());
        Assertions.assertEquals(10, actualOutput.perPage());
        Assertions.assertEquals(2, actualOutput.total());
        Assertions.assertEquals(2, actualOutput.items().size());
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship service and result is empty, should return empty page")
    void testGivenAValidQueryWhenCallsListWorshipServiceAndResultIsEmptyShouldReturnEmptyPage() {
        final var aQuery = new SearchQuery(0, 10, "", "description", "asc");

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(0, actualOutput.total());
        Assertions.assertTrue(actualOutput.items().isEmpty());
    }

    @Test
    @DisplayName("Given persisted active and inactive worship services, when calls list worship service, should return only active")
    void testGivenPersistedActiveAndInactiveWorshipServicesWhenCallsListWorshipServiceShouldReturnOnlyActive() {
        worshipServiceRepository.saveAllAndFlush(List.of(
                WorshipServiceJpaEntity.from(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true)),
                WorshipServiceJpaEntity.from(WorshipService.newWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, false))));

        final var aQuery = new SearchQuery(0, 10, "", "description", "asc");

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(1, actualOutput.total());
        Assertions.assertEquals(1, actualOutput.items().size());
        Assertions.assertEquals(WorshipServiceFixture.DESCRIPTION, actualOutput.items().get(0).description());
    }
}
