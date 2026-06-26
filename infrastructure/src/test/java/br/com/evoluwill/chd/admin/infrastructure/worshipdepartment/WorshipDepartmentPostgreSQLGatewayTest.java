package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import br.com.evoluwill.chd.admin.PostgreSQLGatewayTest;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentRepository;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;

@PostgreSQLGatewayTest
class WorshipDepartmentPostgreSQLGatewayTest {

    @Autowired
    private WorshipDepartmentPostgreSQLGateway worshipDepartmentGateway;

    @Autowired
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    @DisplayName("should inject dependencies")
    void testDependenciesInjected() {
        Assertions.assertNotNull(worshipDepartmentGateway);
        Assertions.assertNotNull(worshipDepartmentRepository);
    }

    @Test
    @DisplayName("Given a valid worship department, when calls create, should return a new worship department")
    void testGivenAValidWorshipDepartmentWhenCallsCreateShouldReturnANewWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);

        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var actualWorshipDepartment = worshipDepartmentGateway.create(aWorshipDepartment);

        Assertions.assertEquals(1, worshipDepartmentRepository.count());
        assertWorshipDepartment(
                actualWorshipDepartment,
                aWorshipDepartment.getId(),
                expectedName,
                expectedIsActive,
                aWorshipDepartment.getCreatedAt(),
                aWorshipDepartment.getUpdatedAt(),
                aWorshipDepartment.getDeletedAt());

        final var actualEntity = worshipDepartmentRepository.findById(aWorshipDepartment.getId().getValue()).get();

        Assertions.assertEquals(aWorshipDepartment.getId().getValue(), actualEntity.getId());
        Assertions.assertEquals(expectedName, actualEntity.getName());
        Assertions.assertEquals(expectedIsActive, actualEntity.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualEntity.getCreatedAt());
        Assertions.assertEquals(aWorshipDepartment.getUpdatedAt(), actualEntity.getUpdatedAt());
        Assertions.assertEquals(aWorshipDepartment.getDeletedAt(), actualEntity.getDeletedAt());
        Assertions.assertNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid worship department, when calls update, should return worship department updated")
    void testGivenAValidWorshipDepartmentWhenCallsUpdateShouldReturnWorshipDepartmentUpdated() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment("Cor", expectedIsActive);

        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        worshipDepartmentRepository.saveAndFlush(WorshipDepartmentJpaEntity.from(aWorshipDepartment));

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        final var actualInvalidEntity = worshipDepartmentRepository.findById(aWorshipDepartment.getId().getValue())
                .get();

        Assertions.assertEquals("Cor", actualInvalidEntity.getName());
        Assertions.assertEquals(expectedIsActive, actualInvalidEntity.isActive());

        final var actualWorshipDepartment = worshipDepartmentGateway.update(
                WorshipDepartment.with(aWorshipDepartment).update(expectedName, expectedIsActive));

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        Assertions.assertEquals(aWorshipDepartment.getId(), actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(aWorshipDepartment.getUpdatedAt().isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertEquals(aWorshipDepartment.getDeletedAt(), actualWorshipDepartment.getDeletedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());

        final var actualEntity = worshipDepartmentRepository.findById(aWorshipDepartment.getId().getValue()).get();

        Assertions.assertEquals(aWorshipDepartment.getId().getValue(), actualEntity.getId());
        Assertions.assertEquals(expectedName, actualEntity.getName());
        Assertions.assertEquals(expectedIsActive, actualEntity.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualEntity.getCreatedAt());
        Assertions.assertTrue(aWorshipDepartment.getUpdatedAt().isBefore(actualEntity.getUpdatedAt()));
        Assertions.assertEquals(aWorshipDepartment.getDeletedAt(), actualEntity.getDeletedAt());
        Assertions.assertNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid worship department inactive, when calls update activating, should activate")
    void testGivenAValidWorshipDepartmentInactiveWhenCallsUpdateActivatingShouldActivate() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, false);

        worshipDepartmentRepository.saveAndFlush(WorshipDepartmentJpaEntity.from(aWorshipDepartment));

        Assertions.assertFalse(aWorshipDepartment.isActive());
        Assertions.assertNotNull(aWorshipDepartment.getDeletedAt());

        final var actualWorshipDepartment = worshipDepartmentGateway.update(
                WorshipDepartment.with(aWorshipDepartment).update(expectedName, expectedIsActive));

        Assertions.assertEquals(aWorshipDepartment.getId(), actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(aWorshipDepartment.getUpdatedAt().isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());

        final var actualEntity = worshipDepartmentRepository.findById(aWorshipDepartment.getId().getValue()).get();

        Assertions.assertEquals(expectedName, actualEntity.getName());
        Assertions.assertEquals(expectedIsActive, actualEntity.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualEntity.getCreatedAt());
        Assertions.assertTrue(aWorshipDepartment.getUpdatedAt().isBefore(actualEntity.getUpdatedAt()));
        Assertions.assertNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid worship department active, when calls update inactivating, should deactivate")
    void testGivenAValidWorshipDepartmentActiveWhenCallsUpdateInactivatingShouldDeactivate() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = false;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, true);

        worshipDepartmentRepository.saveAndFlush(WorshipDepartmentJpaEntity.from(aWorshipDepartment));

        Assertions.assertTrue(aWorshipDepartment.isActive());
        Assertions.assertNull(aWorshipDepartment.getDeletedAt());

        final var actualWorshipDepartment = worshipDepartmentGateway.update(
                WorshipDepartment.with(aWorshipDepartment).update(expectedName, expectedIsActive));

        Assertions.assertEquals(aWorshipDepartment.getId(), actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(aWorshipDepartment.getUpdatedAt().isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());

        final var actualEntity = worshipDepartmentRepository.findById(aWorshipDepartment.getId().getValue()).get();

        Assertions.assertEquals(expectedName, actualEntity.getName());
        Assertions.assertEquals(expectedIsActive, actualEntity.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualEntity.getCreatedAt());
        Assertions.assertTrue(aWorshipDepartment.getUpdatedAt().isBefore(actualEntity.getUpdatedAt()));
        Assertions.assertNotNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given a pre persisted worship department, when calls delete by id, should delete worship department")
    void testGivenAPrePersistedWorshipDepartmentWhenCallsDeleteByIdShouldDeleteWorshipDepartment() {
        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true);

        worshipDepartmentRepository.saveAndFlush(WorshipDepartmentJpaEntity.from(aWorshipDepartment));

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        worshipDepartmentGateway.deleteById(aWorshipDepartment.getId());

        Assertions.assertEquals(0, worshipDepartmentRepository.count());
        Assertions.assertFalse(worshipDepartmentRepository.existsById(aWorshipDepartment.getId().getValue()));
    }

    @Test
    @DisplayName("Given invalid worship department id, when calls delete by id, should not fail")
    void testGivenInvalidWorshipDepartmentIdWhenCallsDeleteByIdShouldNotFail() {
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        worshipDepartmentGateway.deleteById(WorshipDepartmentID.from("invalid"));

        Assertions.assertEquals(0, worshipDepartmentRepository.count());
    }

    @Test
    @DisplayName("Given a pre persisted worship department, when calls find by id, should return worship department")
    void testGivenAPrePersistedWorshipDepartmentWhenCallsFindByIdShouldReturnWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME;
        final var expectedIsActive = true;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);

        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        worshipDepartmentRepository.saveAndFlush(WorshipDepartmentJpaEntity.from(aWorshipDepartment));

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        final var actualWorshipDepartment = worshipDepartmentGateway.findById(aWorshipDepartment.getId()).get();

        Assertions.assertEquals(1, worshipDepartmentRepository.count());

        assertWorshipDepartment(
                actualWorshipDepartment,
                aWorshipDepartment.getId(),
                expectedName,
                expectedIsActive,
                aWorshipDepartment.getCreatedAt(),
                aWorshipDepartment.getUpdatedAt(),
                null);
    }

    @Test
    @DisplayName("Given invalid worship department id, when calls find by id, should return empty")
    void testGivenInvalidWorshipDepartmentIdWhenCallsFindByIdShouldReturnEmpty() {
        final var actualWorshipDepartment = worshipDepartmentGateway.findById(WorshipDepartmentID.from("empty"));

        Assertions.assertTrue(actualWorshipDepartment.isEmpty());
    }

    @Test
    @DisplayName("Given a pre persisted worship department, when calls find by name, should return worship department")
    void testGivenAPrePersistedWorshipDepartmentWhenCallsFindByNameShouldReturnWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME;

        final var aWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, true);

        worshipDepartmentRepository.saveAndFlush(WorshipDepartmentJpaEntity.from(aWorshipDepartment));

        final var actualWorshipDepartment = worshipDepartmentGateway.findByName(expectedName).get();

        Assertions.assertEquals(aWorshipDepartment.getId(), actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertTrue(actualWorshipDepartment.isActive());
        Assertions.assertEquals(aWorshipDepartment.getCreatedAt(), actualWorshipDepartment.getCreatedAt());
        Assertions.assertEquals(aWorshipDepartment.getUpdatedAt(), actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("Given invalid worship department name, when calls find by name, should return empty")
    void testGivenInvalidWorshipDepartmentNameWhenCallsFindByNameShouldReturnEmpty() {
        final var actualWorshipDepartment = worshipDepartmentGateway.findByName("Inexistente");

        Assertions.assertTrue(actualWorshipDepartment.isEmpty());
    }

    @Test
    @DisplayName("Given empty worship departments, when calls find all, should return empty list")
    void testGivenEmptyWorshipDepartmentsWhenCallsFindAllShouldReturnEmptyList() {
        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        final var actualResult = worshipDepartmentGateway.findAll();

        Assertions.assertTrue(actualResult.isEmpty());
    }

    @Test
    @DisplayName("Given pre persisted worship departments, when calls find all, should return all")
    void testGivenPrePersistedWorshipDepartmentsWhenCallsFindAllShouldReturnAll() {
        final var coral = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true);
        final var louvor = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true);
        final var jovens = WorshipDepartment.newWorshipDepartment("Jovens", true);

        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        worshipDepartmentRepository.saveAllAndFlush(List.of(
                WorshipDepartmentJpaEntity.from(coral),
                WorshipDepartmentJpaEntity.from(louvor),
                WorshipDepartmentJpaEntity.from(jovens)));

        Assertions.assertEquals(3, worshipDepartmentRepository.count());

        final var actualResult = worshipDepartmentGateway.findAll();

        Assertions.assertEquals(3, actualResult.size());
        Assertions.assertEquals(
                sorted(List.of(coral.getId(), louvor.getId(), jovens.getId())),
                sorted(actualResult.stream().map(WorshipDepartment::getId).toList()));
    }

    @Test
    @DisplayName("Given pre persisted worship departments, when calls exists by ids, should return ids")
    void testGivenPrePersistedWorshipDepartmentsWhenCallsExistsByIdsShouldReturnIds() {
        final var coral = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true);
        final var louvor = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true);
        final var jovens = WorshipDepartment.newWorshipDepartment("Jovens", true);

        Assertions.assertEquals(0, worshipDepartmentRepository.count());

        worshipDepartmentRepository.saveAllAndFlush(List.of(
                WorshipDepartmentJpaEntity.from(coral),
                WorshipDepartmentJpaEntity.from(louvor),
                WorshipDepartmentJpaEntity.from(jovens)));

        Assertions.assertEquals(3, worshipDepartmentRepository.count());

        final var expectedIds = List.of(coral.getId(), louvor.getId());
        final var ids = List.of(coral.getId(), louvor.getId(), TestIdsFixture.worshipDepartmentId());

        final var actualResult = worshipDepartmentGateway.existsByIds(ids);

        Assertions.assertEquals(expectedIds.size(), actualResult.size());
        Assertions.assertTrue(expectedIds.containsAll(actualResult));
    }

    private void assertWorshipDepartment(
            final WorshipDepartment actualWorshipDepartment,
            final WorshipDepartmentID expectedId,
            final String expectedName,
            final boolean expectedIsActive,
            final Instant expectedCreatedAt,
            final Instant expectedUpdatedAt,
            final Instant expectedDeletedAt) {
        Assertions.assertEquals(expectedId, actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(expectedCreatedAt, actualWorshipDepartment.getCreatedAt());
        Assertions.assertEquals(expectedUpdatedAt, actualWorshipDepartment.getUpdatedAt());
        Assertions.assertEquals(expectedDeletedAt, actualWorshipDepartment.getDeletedAt());
    }

    private List<WorshipDepartmentID> sorted(final List<WorshipDepartmentID> worshipDepartmentIds) {
        return worshipDepartmentIds.stream()
                .sorted(Comparator.comparing(WorshipDepartmentID::getValue))
                .toList();
    }
}
