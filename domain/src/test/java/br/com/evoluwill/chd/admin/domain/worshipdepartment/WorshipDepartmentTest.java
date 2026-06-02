package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import br.com.evoluwill.chd.admin.domain.UnitTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;

class WorshipDepartmentTest extends UnitTest {

    private static final String VALID_NAME = "Coral";

    @Test
    void givenValidParams_whenCallNewWorshipDepartment_shouldInstantiateAWorshipDepartment() {
        final var expectedName = VALID_NAME;
        final var expectedIsActive = true;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);

        Assertions.assertNotNull(actualWorshipDepartment);
        Assertions.assertNotNull(actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenValidParamsWithInactive_whenCallNewWorshipDepartment_shouldInstantiateAWorshipDepartment() {
        final var expectedName = VALID_NAME;
        final var expectedIsActive = false;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);

        Assertions.assertNotNull(actualWorshipDepartment);
        Assertions.assertNotNull(actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getCreatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenInvalidNullName_whenCallNewWorshipDepartmentAndValidate_shouldReceiveAError() {
        final String expectedName = null;
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidEmptyName_whenCallNewWorshipDepartmentAndValidate_shouldReceiveAError() {
        final var expectedName = " ";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be empty";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidNameWithLengthLessThanMinimum_whenCallNewWorshipDepartmentAndValidate_shouldReceiveAError() {
        final var expectedName = "ab";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidNameWithLengthGreaterThanMaximum_whenCallNewWorshipDepartmentAndValidate_shouldReceiveAError() {
        final var expectedName = "a".repeat(51);
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenValidWorshipDepartment_whenCallWithCopyFactory_shouldInstantiateACopy() {
        final var expectedWorshipDepartment = WorshipDepartment.newWorshipDepartment(VALID_NAME, true);

        final var actualCopy = WorshipDepartment.with(expectedWorshipDepartment);

        Assertions.assertNotNull(actualCopy);
        Assertions.assertEquals(expectedWorshipDepartment.getId(), actualCopy.getId());
        Assertions.assertEquals(expectedWorshipDepartment.getName(), actualCopy.getName());
        Assertions.assertEquals(expectedWorshipDepartment.isActive(), actualCopy.isActive());
        Assertions.assertEquals(expectedWorshipDepartment.getCreatedAt(), actualCopy.getCreatedAt());
        Assertions.assertEquals(expectedWorshipDepartment.getUpdatedAt(), actualCopy.getUpdatedAt());
        Assertions.assertEquals(expectedWorshipDepartment.getDeletedAt(), actualCopy.getDeletedAt());
    }

    @Test
    void givenAnActiveWorshipDepartment_whenCallDeactivate_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedIsActive = false;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, true);

        Assertions.assertNotNull(actualWorshipDepartment);
        Assertions.assertTrue(actualWorshipDepartment.isActive());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());

        final var actualCreatedAt = actualWorshipDepartment.getCreatedAt();
        final var actualUpdatedAt = actualWorshipDepartment.getUpdatedAt();

        actualWorshipDepartment.deactivate();

        Assertions.assertNotNull(actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAnInactiveWorshipDepartment_whenCallActivate_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedIsActive = true;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment(expectedName, false);

        Assertions.assertNotNull(actualWorshipDepartment);
        Assertions.assertFalse(actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());

        final var actualCreatedAt = actualWorshipDepartment.getCreatedAt();
        final var actualUpdatedAt = actualWorshipDepartment.getUpdatedAt();

        actualWorshipDepartment.activate();

        Assertions.assertNotNull(actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNotNull(actualWorshipDepartment.getUpdatedAt());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAnAlreadyDeactivatedWorshipDepartment_whenCallDeactivate_shouldKeepSameDeletedAt() {
        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment(VALID_NAME, false);
        final var expectedDeletedAt = actualWorshipDepartment.getDeletedAt();

        actualWorshipDepartment.deactivate();

        Assertions.assertFalse(actualWorshipDepartment.isActive());
        Assertions.assertEquals(expectedDeletedAt, actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAValidInactiveWorshipDepartment_whenCallUpdateWithActivate_shouldReceiveWorshipDepartmentUpdated() {
        final var expectedName = "Infantil";
        final var expectedIsActive = true;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", false);

        Assertions.assertNotNull(actualWorshipDepartment);
        Assertions.assertFalse(actualWorshipDepartment.isActive());
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());

        final var actualCreatedAt = actualWorshipDepartment.getCreatedAt();
        final var actualUpdatedAt = actualWorshipDepartment.getUpdatedAt();

        actualWorshipDepartment.update(expectedName, expectedIsActive);

        Assertions.assertNotNull(actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAValidActiveWorshipDepartment_whenCallUpdateWithInactivate_shouldReceiveWorshipDepartmentUpdated() {
        final var expectedName = "Infantil";
        final var expectedIsActive = false;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        Assertions.assertNotNull(actualWorshipDepartment);
        Assertions.assertTrue(actualWorshipDepartment.isActive());
        Assertions.assertNull(actualWorshipDepartment.getDeletedAt());

        final var actualCreatedAt = actualWorshipDepartment.getCreatedAt();
        final var actualUpdatedAt = actualWorshipDepartment.getUpdatedAt();

        actualWorshipDepartment.update(expectedName, expectedIsActive);

        Assertions.assertNotNull(actualWorshipDepartment.getId());
        Assertions.assertEquals(expectedName, actualWorshipDepartment.getName());
        Assertions.assertEquals(expectedIsActive, actualWorshipDepartment.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipDepartment.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipDepartment.getUpdatedAt()));
        Assertions.assertNotNull(actualWorshipDepartment.getDeletedAt());
    }

    @Test
    void givenAValidWorshipDepartment_whenCallUpdateWithEmptyName_shouldReceiveNotificationException() {
        final var expectedName = " ";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be empty";

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", false);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipDepartment.update(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidWorshipDepartment_whenCallUpdateWithNullName_shouldReceiveNotificationException() {
        final String expectedName = null;
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", false);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipDepartment.update(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidWorshipDepartment_whenCallUpdateWithNameShorterThanMinimum_shouldReceiveNotificationException() {
        final var expectedName = "ab";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipDepartment.update(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidWorshipDepartment_whenCallUpdateWithNameLongerThanMaximum_shouldReceiveNotificationException() {
        final var expectedName = "a".repeat(51);
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 50 characters";

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipDepartment.update(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }
}
