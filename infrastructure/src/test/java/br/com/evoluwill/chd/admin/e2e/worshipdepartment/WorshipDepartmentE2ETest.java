package br.com.evoluwill.chd.admin.e2e.worshipdepartment;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.Assertions;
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
    void asACatalogAdminIShouldBeAbleToCreateANewWorshipDepartmentWithValidValues() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = "Coral";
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
    void asACatalogAdminIShouldBeAbleToListAllWorshipDepartments() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        givenAWorshipDepartment("Coral", true);
        givenAWorshipDepartment("Louvor", true);
        givenAWorshipDepartment("Jovens", true);

        listAllWorshipDepartments()
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("Coral", "Louvor", "Jovens")));
    }

    @Test
    void asACatalogAdminIShouldBeAbleToGetAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = "Coral";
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
    void asACatalogAdminIShouldBeAbleToSeeATreatedErrorByGettingANotFoundWorshipDepartment() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var aRequest = get("/worship-departments/123")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON);

        this.mvc.perform(aRequest)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", equalTo("WorshipDepartment with ID 123 was not found")));
    }

    @Test
    void asACatalogAdminIShouldBeAbleToUpdateAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var actualId = givenAWorshipDepartment("Cor", true);

        final var expectedName = "Coral";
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
    void asACatalogAdminIShouldBeAbleToInactivateAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = "Coral";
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
    void asACatalogAdminIShouldBeAbleToActivateAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var expectedName = "Coral";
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
    void asACatalogAdminIShouldBeAbleToDeleteAWorshipDepartmentByItsIdentifier() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var actualId = givenAWorshipDepartment("Coral", true);

        deleteAWorshipDepartment(actualId)
                .andExpect(status().isNoContent());

        Assertions.assertFalse(worshipDepartmentRepository.existsById(actualId.getValue()));
    }

    @Test
    void asACatalogAdminIShouldNotSeeAnErrorByDeletingANotExistentWorshipDepartment() throws Exception {
        Assertions.assertTrue(E2EPostgreSQLExtension.isRunning());
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        deleteAWorshipDepartment(WorshipDepartmentID.from("12313"))
                .andExpect(status().isNoContent());

        Assertions.assertEquals(0, worshipDepartmentRepository.count());
    }
}
