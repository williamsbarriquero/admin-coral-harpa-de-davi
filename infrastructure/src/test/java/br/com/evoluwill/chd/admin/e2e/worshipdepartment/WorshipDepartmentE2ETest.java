package br.com.evoluwill.chd.admin.e2e.worshipdepartment;

import static org.hamcrest.Matchers.containsInAnyOrder;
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
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.e2e.MockDsl;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.models.UpdateWorshipDepartmentRequest;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.infrastructure.fixture.ApiPathsFixture;

@E2ETest
class WorshipDepartmentE2ETest implements MockDsl {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @DynamicPropertySource
    static void setDatasourceProperties(final DynamicPropertyRegistry registry) {
        registry.add("postgres.port", E2EPostgreSQLExtension::mappedPort);
    }

    @Override
    public MockMvc mvc() {
        return this.mvc;
    }

    @Test
    @DisplayName("As a catalog admin I should be able to create a new worship department with valid values")
    void testAsACatalogAdminIShouldBeAbleToCreateANewWorshipDepartmentWithValidValues() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var actualId = givenAWorshipDepartment(expectedName, expectedIsActive);

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to list all worship departments")
    void testAsACatalogAdminIShouldBeAbleToListAllWorshipDepartments() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);
        givenAWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true);
        givenAWorshipDepartment("Jovens", true);

        listAllWorshipDepartments()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder(WorshipDepartmentFixture.NAME, WorshipDepartmentFixture.NAME_LOUVOR, "Jovens")));
    }

    @Test
    @DisplayName("As a catalog admin I should be able to get a worship department by its identifier")
    void testAsACatalogAdminIShouldBeAbleToGetAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = WorshipDepartmentFixture.NAME;
        final Boolean expectedIsActive = true;

        final var actualId = givenAWorshipDepartment(expectedName, expectedIsActive);

        final var actualWorshipDepartment = retrieveAWorshipDepartment(actualId);

        Assertions.assertEquals(expectedName, actualWorshipDepartment.name());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.active());
        Assertions.assertNotNull(actualWorshipDepartment.createdAt());
        Assertions.assertNotNull(actualWorshipDepartment.updatedAt());
        Assertions.assertNull(actualWorshipDepartment.deletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to see a treated error by getting a not found worship department")
    void testAsACatalogAdminIShouldBeAbleToSeeATreatedErrorByGettingANotFoundWorshipDepartment() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var aRequest = get(ApiPathsFixture.worshipDepartmentLocation(TestIdsFixture.FIXED_ID))
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        this.mvc.perform(aRequest)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", equalTo(TestMessagesFixture.worshipDepartmentNotFoundMessage())));
    }

    @Test
    @DisplayName("As a catalog admin I should be able to update a worship department by its identifier")
    void testAsACatalogAdminIShouldBeAbleToUpdateAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var actualId = givenAWorshipDepartment("Cor", true);

        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aRequestBody = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

        updateAWorshipDepartment(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to inactivate a worship department by its identifier")
    void testAsACatalogAdminIShouldBeAbleToInactivateAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = false;

        final var actualId = givenAWorshipDepartment(expectedName, true);

        final var aRequestBody = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

        updateAWorshipDepartment(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to activate a worship department by its identifier")
    void testAsACatalogAdminIShouldBeAbleToActivateAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var actualId = givenAWorshipDepartment(expectedName, false);

        final var aRequestBody = new UpdateWorshipDepartmentRequest(expectedName, expectedIsActive);

        updateAWorshipDepartment(actualId, aRequestBody)
                .andExpect(status().isOk());

        final var actualWorshipDepartment = worshipDepartmentRepository.findById(actualId.getValue()).get();

        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("As a catalog admin I should be able to delete a worship department by its identifier")
    void testAsACatalogAdminIShouldBeAbleToDeleteAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var actualId = givenAWorshipDepartment(WorshipDepartmentFixture.NAME, true);

        deleteAWorshipDepartment(actualId)
                .andExpect(status().isNoContent());

        Assertions.assertFalse(worshipDepartmentRepository.existsById(actualId.getValue()));
    }

    @Test
    @DisplayName("As a catalog admin I should not see an error by deleting a not existent worship department")
    void testAsACatalogAdminIShouldNotSeeAnErrorByDeletingANotExistentWorshipDepartment() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        deleteAWorshipDepartment(WorshipDepartmentID.from("12313"))
                .andExpect(status().isNoContent());

        Assertions.assertEquals(0, worshipDepartmentRepository.count());
    }
}
