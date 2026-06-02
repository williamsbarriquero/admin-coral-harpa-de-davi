package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence;

import org.hibernate.PropertyValueException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import br.com.evoluwill.chd.admin.PostgreSQLGatewayTest;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;

@PostgreSQLGatewayTest
class WorshipDepartmentRepositoryTest {

    @Autowired
    private WorshipDepartmentRepository worshipDepartmentRepository;

    @Test
    void givenAnInvalidNullName_whenCallsSave_shouldReturnError() {
        final var expectedPropertyName = "name";
        final var expectedMessage = "not-null property references a null or transient value : br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity.name";

        final var worshipDepartment = WorshipDepartment.newWorshipDepartment("Coral", true);

        final var anEntity = WorshipDepartmentJpaEntity.from(worshipDepartment);
        anEntity.setName(null);

        final var actualException = Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> worshipDepartmentRepository.saveAndFlush(anEntity));

        assertNullFieldViolation(actualException, expectedPropertyName, expectedMessage, "NAME");
    }

    @Test
    void givenAnInvalidNullCreatedAt_whenCallsSave_shouldReturnError() {
        final var expectedPropertyName = "createdAt";
        final var expectedMessage = "not-null property references a null or transient value : br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity.createdAt";

        final var worshipDepartment = WorshipDepartment.newWorshipDepartment("Coral", true);

        final var anEntity = WorshipDepartmentJpaEntity.from(worshipDepartment);
        anEntity.setCreatedAt(null);

        final var actualException = Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> worshipDepartmentRepository.saveAndFlush(anEntity));

        assertNullFieldViolation(actualException, expectedPropertyName, expectedMessage, "CREATED_AT");
    }

    @Test
    void givenAnInvalidNullUpdatedAt_whenCallsSave_shouldReturnError() {
        final var expectedPropertyName = "updatedAt";
        final var expectedMessage = "not-null property references a null or transient value : br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence.WorshipDepartmentJpaEntity.updatedAt";

        final var worshipDepartment = WorshipDepartment.newWorshipDepartment("Coral", true);

        final var anEntity = WorshipDepartmentJpaEntity.from(worshipDepartment);
        anEntity.setUpdatedAt(null);

        final var actualException = Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> worshipDepartmentRepository.saveAndFlush(anEntity));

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
