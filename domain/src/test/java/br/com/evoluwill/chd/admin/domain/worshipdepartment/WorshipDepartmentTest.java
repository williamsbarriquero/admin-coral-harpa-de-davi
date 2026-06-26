package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.evoluwill.chd.admin.domain.UnitTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;

class WorshipDepartmentTest extends UnitTest {

    @Test
    @DisplayName("Given valid params, when call new worship department, should instantiate a worship department")
    void testGivenValidParamsWhenCallNewWorshipDepartmentShouldInstantiateAWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME;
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
    @DisplayName("Given valid params with inactive, when call new worship department, should instantiate a worship department")
    void testGivenValidParamsWithInactiveWhenCallNewWorshipDepartmentShouldInstantiateAWorshipDepartment() {
        final var expectedName = WorshipDepartmentFixture.NAME;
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
    @DisplayName("Given invalid null name, when call new worship department and validate, should receive a error")
    void testGivenInvalidNullNameWhenCallNewWorshipDepartmentAndValidateShouldReceiveAError() {
        final String expectedName = null;
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid empty name, when call new worship department and validate, should receive a error")
    void testGivenInvalidEmptyNameWhenCallNewWorshipDepartmentAndValidateShouldReceiveAError() {
        final var expectedName = " ";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipDepartment.newWorshipDepartment(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid name with length less than minimum, when call new worship department and validate, should receive a error")
    void testGivenInvalidNameWithLengthLessThanMinimumWhenCallNewWorshipDepartmentAndValidateShouldReceiveAError() {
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
    @DisplayName("Given invalid name with length greater than maximum, when call new worship department and validate, should receive a error")
    void testGivenInvalidNameWithLengthGreaterThanMaximumWhenCallNewWorshipDepartmentAndValidateShouldReceiveAError() {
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
    @DisplayName("Given valid worship department, when call with copy factory, should instantiate a copy")
    void testGivenValidWorshipDepartmentWhenCallWithCopyFactoryShouldInstantiateACopy() {
        final var expectedWorshipDepartment = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true);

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
    @DisplayName("Given an active worship department, when call deactivate, should receive o k")
    void testGivenAnActiveWorshipDepartmentWhenCallDeactivateShouldReceiveOK() {
        final var expectedName = WorshipDepartmentFixture.NAME;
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
    @DisplayName("Given an inactive worship department, when call activate, should receive o k")
    void testGivenAnInactiveWorshipDepartmentWhenCallActivateShouldReceiveOK() {
        final var expectedName = WorshipDepartmentFixture.NAME;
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
    @DisplayName("Given an already deactivated worship department, when call deactivate, should keep same deleted at")
    void testGivenAnAlreadyDeactivatedWorshipDepartmentWhenCallDeactivateShouldKeepSameDeletedAt() {
        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, false);
        final var expectedDeletedAt = actualWorshipDepartment.getDeletedAt();

        actualWorshipDepartment.deactivate();

        Assertions.assertFalse(actualWorshipDepartment.isActive());
        Assertions.assertEquals(expectedDeletedAt, actualWorshipDepartment.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid inactive worship department, when call update with activate, should receive worship department updated")
    void testGivenAValidInactiveWorshipDepartmentWhenCallUpdateWithActivateShouldReceiveWorshipDepartmentUpdated() {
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
    @DisplayName("Given a valid active worship department, when call update with inactivate, should receive worship department updated")
    void testGivenAValidActiveWorshipDepartmentWhenCallUpdateWithInactivateShouldReceiveWorshipDepartmentUpdated() {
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
    @DisplayName("Given a valid worship department, when call update with empty name, should receive notification exception")
    void testGivenAValidWorshipDepartmentWhenCallUpdateWithEmptyNameShouldReceiveNotificationException() {
        final var expectedName = " ";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", false);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipDepartment.update(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid worship department, when call update with null name, should receive notification exception")
    void testGivenAValidWorshipDepartmentWhenCallUpdateWithNullNameShouldReceiveNotificationException() {
        final String expectedName = null;
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var actualWorshipDepartment = WorshipDepartment.newWorshipDepartment("louvor", false);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipDepartment.update(expectedName, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid worship department, when call update with name shorter than minimum, should receive notification exception")
    void testGivenAValidWorshipDepartmentWhenCallUpdateWithNameShorterThanMinimumShouldReceiveNotificationException() {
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
    @DisplayName("Given a valid worship department, when call update with name longer than maximum, should receive notification exception")
    void testGivenAValidWorshipDepartmentWhenCallUpdateWithNameLongerThanMaximumShouldReceiveNotificationException() {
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
