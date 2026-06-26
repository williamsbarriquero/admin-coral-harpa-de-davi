package br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence;

import org.hibernate.PropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import br.com.evoluwill.chd.admin.PostgreSQLGatewayTest;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;

@PostgreSQLGatewayTest
class WorshipServiceRepositoryTest {

    @Autowired
    private WorshipServiceRepository worshipServiceRepository;

    @Test
    @DisplayName("Given an invalid null description, when calls save, should return error")
    void testGivenAnInvalidNullDescriptionWhenCallsSaveShouldReturnError() {
        final var expectedPropertyName = "description";
        final var expectedMessage = "not-null property references a null or transient value : br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceJpaEntity.description";

        final var worshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var anEntity = WorshipServiceJpaEntity.from(worshipService);
        anEntity.setDescription(null);

        final var actualException = Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> worshipServiceRepository.saveAndFlush(anEntity));

        assertNullFieldViolation(actualException, expectedPropertyName, expectedMessage, "DESCRIPTION");
    }

    @Test
    @DisplayName("Given an invalid null created at, when calls save, should return error")
    void testGivenAnInvalidNullCreatedAtWhenCallsSaveShouldReturnError() {
        final var expectedPropertyName = "createdAt";
        final var expectedMessage = "not-null property references a null or transient value : br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceJpaEntity.createdAt";

        final var worshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var anEntity = WorshipServiceJpaEntity.from(worshipService);
        anEntity.setCreatedAt(null);

        final var actualException = Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> worshipServiceRepository.saveAndFlush(anEntity));

        assertNullFieldViolation(actualException, expectedPropertyName, expectedMessage, "CREATED_AT");
    }

    @Test
    @DisplayName("Given an invalid null updated at, when calls save, should return error")
    void testGivenAnInvalidNullUpdatedAtWhenCallsSaveShouldReturnError() {
        final var expectedPropertyName = "updatedAt";
        final var expectedMessage = "not-null property references a null or transient value : br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceJpaEntity.updatedAt";

        final var worshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var anEntity = WorshipServiceJpaEntity.from(worshipService);
        anEntity.setUpdatedAt(null);

        final var actualException = Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> worshipServiceRepository.saveAndFlush(anEntity));

        assertNullFieldViolation(actualException, expectedPropertyName, expectedMessage, "UPDATED_AT");
    }

    private static void assertNullFieldViolation(
            final DataIntegrityViolationException actualException,
            final String expectedPropertyName,
            final String expectedMessage,
            final String sqlColumnHint) {
        final var actualCause = actualException.getCause();
        if (actualCause instanceof PropertyValueException pve) {
            Assertions.assertEquals(expectedPropertyName, pve.getPropertyName());
            Assertions.assertEquals(expectedMessage, pve.getMessage());
        } else if (actualCause instanceof ConstraintViolationException) {
            final var msg = actualCause.getMessage() != null ? actualCause.getMessage() : "";
            Assertions.assertTrue(
                    msg.contains(sqlColumnHint) || msg.toLowerCase().contains(expectedPropertyName.toLowerCase()),
                    msg);
        } else {
            Assertions.fail("Unexpected cause type: " + actualCause);
        }
    }
}
