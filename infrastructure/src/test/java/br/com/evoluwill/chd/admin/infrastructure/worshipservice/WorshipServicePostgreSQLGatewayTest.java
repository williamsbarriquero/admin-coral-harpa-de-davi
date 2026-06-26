package br.com.evoluwill.chd.admin.infrastructure.worshipservice;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;

import br.com.evoluwill.chd.admin.PostgreSQLGatewayTest;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;

@PostgreSQLGatewayTest
class WorshipServicePostgreSQLGatewayTest {

    @Autowired
    private WorshipServicePostgreSQLGateway worshipServiceGateway;

    @Autowired
    private WorshipServiceRepository worshipServiceRepository;

    @Test
    @DisplayName("should inject dependencies")
    void testDependenciesInjected() {
        Assertions.assertNotNull(worshipServiceGateway);
        Assertions.assertNotNull(worshipServiceRepository);
    }

    @Test
    @DisplayName("Given a valid worship service, when calls create, should return a new worship service")
    void testGivenAValidWorshipServiceWhenCallsCreateShouldReturnANewWorshipService() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var aWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);

        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var actualWorshipService = worshipServiceGateway.create(aWorshipService);

        Assertions.assertEquals(1, worshipServiceRepository.count());
        assertWorshipService(
                actualWorshipService,
                aWorshipService.getId(),
                expectedDescription,
                expectedIsActive,
                aWorshipService.getCreatedAt(),
                aWorshipService.getUpdatedAt(),
                aWorshipService.getDeletedAt());

        final var actualEntity = worshipServiceRepository.findById(aWorshipService.getId().getValue()).get();

        Assertions.assertEquals(aWorshipService.getId().getValue(), actualEntity.getId());
        Assertions.assertEquals(expectedDescription, actualEntity.getDescription());
        Assertions.assertEquals(expectedIsActive, actualEntity.isActive());
        Assertions.assertEquals(aWorshipService.getCreatedAt(), actualEntity.getCreatedAt());
        Assertions.assertEquals(aWorshipService.getUpdatedAt(), actualEntity.getUpdatedAt());
        Assertions.assertNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid inactive worship service, when calls create, should persist with deleted at")
    void testGivenAValidInactiveWorshipServiceWhenCallsCreateShouldPersistWithDeletedAt() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = false;

        final var aWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);

        final var actualWorshipService = worshipServiceGateway.create(aWorshipService);

        Assertions.assertEquals(1, worshipServiceRepository.count());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());

        final var actualEntity = worshipServiceRepository.findById(aWorshipService.getId().getValue()).get();

        Assertions.assertEquals(expectedIsActive, actualEntity.isActive());
        Assertions.assertNotNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid worship service, when calls update, should return worship service updated")
    void testGivenAValidWorshipServiceWhenCallsUpdateShouldReturnWorshipServiceUpdated() {
        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;

        final var aWorshipService = WorshipService.newWorshipService("Cor", true);

        worshipServiceRepository.saveAndFlush(WorshipServiceJpaEntity.from(aWorshipService));

        Assertions.assertEquals(1, worshipServiceRepository.count());

        final var actualWorshipService = worshipServiceGateway.update(
                WorshipService.with(aWorshipService).update(expectedDescription));

        Assertions.assertEquals(1, worshipServiceRepository.count());

        Assertions.assertEquals(aWorshipService.getId(), actualWorshipService.getId());
        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertTrue(actualWorshipService.isActive());
        Assertions.assertEquals(aWorshipService.getCreatedAt(), actualWorshipService.getCreatedAt());
        Assertions.assertTrue(aWorshipService.getUpdatedAt().isBefore(actualWorshipService.getUpdatedAt()));
        Assertions.assertNull(actualWorshipService.getDeletedAt());

        final var actualEntity = worshipServiceRepository.findById(aWorshipService.getId().getValue()).get();

        Assertions.assertEquals(expectedDescription, actualEntity.getDescription());
        Assertions.assertTrue(aWorshipService.getUpdatedAt().isBefore(actualEntity.getUpdatedAt()));
        Assertions.assertNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid active worship service, when calls update deactivating, should soft delete")
    void testGivenAValidActiveWorshipServiceWhenCallsUpdateDeactivatingShouldSoftDelete() {
        final var aWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        worshipServiceRepository.saveAndFlush(WorshipServiceJpaEntity.from(aWorshipService));

        final var actualWorshipService = worshipServiceGateway.update(
                WorshipService.with(aWorshipService).deactivate());

        Assertions.assertEquals(1, worshipServiceRepository.count());
        Assertions.assertFalse(actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());

        final var actualEntity = worshipServiceRepository.findById(aWorshipService.getId().getValue()).get();

        Assertions.assertFalse(actualEntity.isActive());
        Assertions.assertNotNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a pre persisted worship service, when calls find by id, should return worship service")
    void testGivenAPrePersistedWorshipServiceWhenCallsFindByIdShouldReturnWorshipService() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var aWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);

        worshipServiceRepository.saveAndFlush(WorshipServiceJpaEntity.from(aWorshipService));

        Assertions.assertEquals(1, worshipServiceRepository.count());

        final var actualWorshipService = worshipServiceGateway.findById(aWorshipService.getId()).get();

        assertWorshipService(
                actualWorshipService,
                aWorshipService.getId(),
                expectedDescription,
                expectedIsActive,
                aWorshipService.getCreatedAt(),
                aWorshipService.getUpdatedAt(),
                null);
    }

    @Test
    @DisplayName("Given invalid worship service id, when calls find by id, should return empty")
    void testGivenInvalidWorshipServiceIdWhenCallsFindByIdShouldReturnEmpty() {
        final var actualWorshipService = worshipServiceGateway.findById(WorshipServiceID.from("empty"));

        Assertions.assertTrue(actualWorshipService.isEmpty());
    }

    @Test
    @DisplayName("Given empty worship services, when calls find all, should return empty page")
    void testGivenEmptyWorshipServicesWhenCallsFindAllShouldReturnEmptyPage() {
        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "";
        final var expectedSort = "description";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 0;

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = worshipServiceGateway.findAll(aQuery);

        Assertions.assertEquals(expectedPage, actualPage.currentPage());
        Assertions.assertEquals(expectedPerPage, actualPage.perPage());
        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedTotal, actualPage.items().size());
    }

    @Test
    @DisplayName("Given persisted active and inactive worship services, when calls find all, should return only active")
    void testGivenPersistedActiveAndInactiveWorshipServicesWhenCallsFindAllShouldReturnOnlyActive() {
        final var active = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);
        final var inactive = WorshipService.newWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, false);

        worshipServiceRepository.saveAllAndFlush(java.util.List.of(
                WorshipServiceJpaEntity.from(active),
                WorshipServiceJpaEntity.from(inactive)));

        Assertions.assertEquals(2, worshipServiceRepository.count());

        final var aQuery = new SearchQuery(0, 10, "", "description", "asc");

        final var actualPage = worshipServiceGateway.findAll(aQuery);

        Assertions.assertEquals(1, actualPage.total());
        Assertions.assertEquals(1, actualPage.items().size());
        Assertions.assertEquals(WorshipServiceFixture.DESCRIPTION, actualPage.items().get(0).getDescription());
    }

    @ParameterizedTest
    @CsvSource({
            "dominical,0,10,1,1,Culto Dominical",
            "jovens,0,10,1,1,Culto de Jovens",
            "culto,0,10,2,2,Culto Dominical", })
    @DisplayName("Given valid term {0}, when calls find all, should return filtered")
    void testGivenAValidTermWhenCallsFindAllShouldReturnFiltered(
            final String expectedTerms,
            final int expectedPage,
            final int expectedPerPage,
            final int expectedItemsCount,
            final long expectedTotal,
            final String expectedDescription) {
        mockWorshipServices();
        final var expectedSort = "description";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = worshipServiceGateway.findAll(aQuery);

        Assertions.assertEquals(expectedPage, actualPage.currentPage());
        Assertions.assertEquals(expectedPerPage, actualPage.perPage());
        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedItemsCount, actualPage.items().size());
        Assertions.assertEquals(expectedDescription, actualPage.items().get(0).getDescription());
    }

    @ParameterizedTest
    @CsvSource({
            "description,asc,0,10,2,2,Culto Dominical",
            "description,desc,0,10,2,2,Culto de Jovens", })
    @DisplayName("Given valid sort {0} and direction {1}, when calls find all, should return ordered")
    void testGivenAValidSortAndDirectionWhenCallsFindAllShouldReturnOrdered(
            final String expectedSort,
            final String expectedDirection,
            final int expectedPage,
            final int expectedPerPage,
            final int expectedItemsCount,
            final long expectedTotal,
            final String expectedDescription) {
        mockWorshipServices();
        final var expectedTerms = "";

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualPage = worshipServiceGateway.findAll(aQuery);

        Assertions.assertEquals(expectedTotal, actualPage.total());
        Assertions.assertEquals(expectedItemsCount, actualPage.items().size());
        Assertions.assertEquals(expectedDescription, actualPage.items().get(0).getDescription());
    }

    @Test
    @DisplayName("Given a page beyond total, when calls find all, should return empty items keeping total")
    void testGivenAPageBeyondTotalWhenCallsFindAllShouldReturnEmptyItemsKeepingTotal() {
        mockWorshipServices();

        final var aQuery = new SearchQuery(3, 1, "", "description", "asc");

        final var actualPage = worshipServiceGateway.findAll(aQuery);

        Assertions.assertEquals(2, actualPage.total());
        Assertions.assertEquals(0, actualPage.items().size());
    }

    private void mockWorshipServices() {
        worshipServiceRepository.saveAllAndFlush(java.util.List.of(
                WorshipServiceJpaEntity.from(WorshipService.newWorshipService("Culto Dominical", true)),
                WorshipServiceJpaEntity.from(WorshipService.newWorshipService("Culto de Jovens", true))));
    }

    private void assertWorshipService(
            final WorshipService actualWorshipService,
            final WorshipServiceID expectedId,
            final String expectedDescription,
            final boolean expectedIsActive,
            final Instant expectedCreatedAt,
            final Instant expectedUpdatedAt,
            final Instant expectedDeletedAt) {
        Assertions.assertEquals(expectedId, actualWorshipService.getId());
        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertEquals(expectedCreatedAt, actualWorshipService.getCreatedAt());
        Assertions.assertEquals(expectedUpdatedAt, actualWorshipService.getUpdatedAt());
        Assertions.assertEquals(expectedDeletedAt, actualWorshipService.getDeletedAt());
    }
}
