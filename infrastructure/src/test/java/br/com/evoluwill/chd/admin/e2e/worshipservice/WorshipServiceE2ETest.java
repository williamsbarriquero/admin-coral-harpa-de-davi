package br.com.evoluwill.chd.admin.e2e.worshipservice;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.evoluwill.chd.admin.E2EPostgreSQLExtension;
import br.com.evoluwill.chd.admin.E2ETest;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceID;
import br.com.evoluwill.chd.admin.e2e.MockDsl;
import br.com.evoluwill.chd.admin.infrastructure.fixture.ApiPathsFixture;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.models.UpdateWorshipServiceRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;

@E2ETest
class WorshipServiceE2ETest implements MockDsl {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private WorshipServiceRepository worshipServiceRepository;

    @DynamicPropertySource
    static void setDatasourceProperties(final DynamicPropertyRegistry registry) {
        registry.add("postgres.port", E2EPostgreSQLExtension::mappedPort);
    }

    @Override
    public MockMvc mvc() {
        return this.mvc;
    }

    @Test
    @DisplayName("As a catalog admin I should be able to create a new worship service with valid values")
    void testAsACatalogAdminIShouldBeAbleToCreateANewWorshipServiceWithValidValues() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var actualId = givenAWorshipService(expectedDescription, expectedIsActive);

        final var actualWorshipService = worshipServiceRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getCreatedAt());
        Assertions.assertNotNull(actualWorshipService.getUpdatedAt());
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to list all worship services paginated")
    void testAsACatalogAdminIShouldBeAbleToListAllWorshipServicesPaginated() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        givenAWorshipService(WorshipServiceFixture.DESCRIPTION, true);
        givenAWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, true);
        givenAWorshipService("Culto Vespertino", true);

        listWorshipServices(0, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(0)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].description", equalTo(WorshipServiceFixture.DESCRIPTION)));

        listWorshipServices(1, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(1)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].description", equalTo(WorshipServiceFixture.ALT_DESCRIPTION)));

        listWorshipServices(2, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(2)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].description", equalTo("Culto Vespertino")));

        listWorshipServices(3, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_page", equalTo(3)))
                .andExpect(jsonPath("$.per_page", equalTo(1)))
                .andExpect(jsonPath("$.total", equalTo(3)))
                .andExpect(jsonPath("$.items", hasSize(0)));
    }

    @Test
    @DisplayName("As a catalog admin I should be able to search worship services by description")
    void testAsACatalogAdminIShouldBeAbleToSearchWorshipServicesByDescription() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        givenAWorshipService(WorshipServiceFixture.DESCRIPTION, true);
        givenAWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, true);

        listWorshipServices(0, 10, "dominical")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", equalTo(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].description", equalTo(WorshipServiceFixture.DESCRIPTION)));

        listWorshipServices(0, 10, "jovens")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", equalTo(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].description", equalTo(WorshipServiceFixture.ALT_DESCRIPTION)));

        listWorshipServices(0, 10, "culto")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", equalTo(2)))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    @DisplayName("As a catalog admin I should be able to get a worship service by its identifier")
    void testAsACatalogAdminIShouldBeAbleToGetAWorshipServiceByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final Boolean expectedIsActive = true;

        final var actualId = givenAWorshipService(expectedDescription, expectedIsActive);

        final var actualWorshipService = retrieveAWorshipService(actualId);

        Assertions.assertEquals(expectedDescription, actualWorshipService.description());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.active());
        Assertions.assertNotNull(actualWorshipService.createdAt());
        Assertions.assertNotNull(actualWorshipService.updatedAt());
        Assertions.assertNull(actualWorshipService.deletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to see a treated error by getting a not found worship service")
    void testAsACatalogAdminIShouldBeAbleToSeeATreatedErrorByGettingANotFoundWorshipService() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var aRequest = get(ApiPathsFixture.worshipServiceLocation(TestIdsFixture.FIXED_ID))
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        this.mvc.perform(aRequest)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", equalTo(TestMessagesFixture.worshipServiceNotFoundMessage())));
    }

    @Test
    @DisplayName("As a catalog admin I should be able to update a worship service by its identifier")
    void testAsACatalogAdminIShouldBeAbleToUpdateAWorshipServiceByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var actualId = givenAWorshipService("Cor", true);

        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;

        final var aRequestBody = new UpdateWorshipServiceRequest(expectedDescription);

        updateAWorshipService(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualWorshipService = worshipServiceRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertTrue(actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getCreatedAt());
        Assertions.assertNotNull(actualWorshipService.getUpdatedAt());
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to delete a worship service by its identifier")
    void testAsACatalogAdminIShouldBeAbleToDeleteAWorshipServiceByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var actualId = givenAWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        deleteAWorshipService(actualId)
                .andExpect(status().isNoContent());

        final var actualWorshipService = worshipServiceRepository.findById(actualId.getValue()).get();

        Assertions.assertFalse(actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should not see deleted worship services in the list")
    void testAsACatalogAdminIShouldNotSeeDeletedWorshipServicesInTheList() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        final var activeId = givenAWorshipService(WorshipServiceFixture.DESCRIPTION, true);
        final var deletedId = givenAWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, true);

        deleteAWorshipService(deletedId)
                .andExpect(status().isNoContent());

        listWorshipServices(0, 10)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", equalTo(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].id", equalTo(activeId.getValue())))
                .andExpect(jsonPath("$.items[0].description", equalTo(WorshipServiceFixture.DESCRIPTION)));

        Assertions.assertEquals(2, worshipServiceRepository.count());
    }

    @Test
    @DisplayName("As a catalog admin I should not see an error by deleting a not existent worship service")
    void testAsACatalogAdminIShouldNotSeeAnErrorByDeletingANotExistentWorshipService() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipServiceRepository.count());

        deleteAWorshipService(WorshipServiceID.from("12313"))
                .andExpect(status().isNoContent());

        Assertions.assertEquals(0, worshipServiceRepository.count());
    }
}
