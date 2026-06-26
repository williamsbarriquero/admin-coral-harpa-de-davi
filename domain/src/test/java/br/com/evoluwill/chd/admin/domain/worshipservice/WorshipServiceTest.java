package br.com.evoluwill.chd.admin.domain.worshipservice;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.evoluwill.chd.admin.domain.UnitTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;

class WorshipServiceTest extends UnitTest {

    @Test
    @DisplayName("Given valid params, when call new worship service, should instantiate a worship service")
    void testGivenValidParamsWhenCallNewWorshipServiceShouldInstantiateAWorshipService() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = true;

        final var actualWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);

        Assertions.assertNotNull(actualWorshipService);
        Assertions.assertNotNull(actualWorshipService.getId());
        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getCreatedAt());
        Assertions.assertNotNull(actualWorshipService.getUpdatedAt());
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given valid params with inactive, when call new worship service, should set deleted at")
    void testGivenValidParamsWithInactiveWhenCallNewWorshipServiceShouldSetDeletedAt() {
        final var expectedDescription = WorshipServiceFixture.DESCRIPTION;
        final var expectedIsActive = false;

        final var actualWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);

        Assertions.assertNotNull(actualWorshipService);
        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertEquals(expectedIsActive, actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getCreatedAt());
        Assertions.assertNotNull(actualWorshipService.getUpdatedAt());
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given invalid null description, when call new worship service and validate, should receive a error")
    void testGivenInvalidNullDescriptionWhenCallNewWorshipServiceAndValidateShouldReceiveAError() {
        final String expectedDescription = null;
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipService.newWorshipService(expectedDescription, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid empty description, when call new worship service and validate, should receive a error")
    void testGivenInvalidEmptyDescriptionWhenCallNewWorshipServiceAndValidateShouldReceiveAError() {
        final var expectedDescription = " ";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_EMPTY;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipService.newWorshipService(expectedDescription, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid description shorter than minimum, when call new worship service and validate, should receive a error")
    void testGivenInvalidDescriptionShorterThanMinimumWhenCallNewWorshipServiceAndValidateShouldReceiveAError() {
        final var expectedDescription = "ab";
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_LENGTH;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipService.newWorshipService(expectedDescription, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid description longer than maximum, when call new worship service and validate, should receive a error")
    void testGivenInvalidDescriptionLongerThanMaximumWhenCallNewWorshipServiceAndValidateShouldReceiveAError() {
        final var expectedDescription = "a".repeat(51);
        final var expectedIsActive = true;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_LENGTH;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            WorshipService.newWorshipService(expectedDescription, expectedIsActive);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a description with surrounding spaces, when call new worship service, should trim on validation")
    void testGivenADescriptionWithSurroundingSpacesWhenCallNewWorshipServiceShouldTrimOnValidation() {
        final var expectedDescription = "  Culto  ";
        final var expectedIsActive = true;

        final var actualWorshipService = WorshipService.newWorshipService(expectedDescription, expectedIsActive);

        Assertions.assertNotNull(actualWorshipService);
        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
    }

    @Test
    @DisplayName("Given valid worship service, when call with copy factory, should instantiate a copy")
    void testGivenValidWorshipServiceWhenCallWithCopyFactoryShouldInstantiateACopy() {
        final var expectedWorshipService = WorshipServiceFixture.newDefaultWorshipService();

        final var actualCopy = WorshipService.with(expectedWorshipService);

        Assertions.assertNotNull(actualCopy);
        Assertions.assertEquals(expectedWorshipService.getId(), actualCopy.getId());
        Assertions.assertEquals(expectedWorshipService.getDescription(), actualCopy.getDescription());
        Assertions.assertEquals(expectedWorshipService.isActive(), actualCopy.isActive());
        Assertions.assertEquals(expectedWorshipService.getCreatedAt(), actualCopy.getCreatedAt());
        Assertions.assertEquals(expectedWorshipService.getUpdatedAt(), actualCopy.getUpdatedAt());
        Assertions.assertEquals(expectedWorshipService.getDeletedAt(), actualCopy.getDeletedAt());
    }

    @Test
    @DisplayName("Given an active worship service, when call deactivate, should receive o k")
    void testGivenAnActiveWorshipServiceWhenCallDeactivateShouldReceiveOK() {
        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        Assertions.assertTrue(actualWorshipService.isActive());
        Assertions.assertNull(actualWorshipService.getDeletedAt());

        final var actualCreatedAt = actualWorshipService.getCreatedAt();
        final var actualUpdatedAt = actualWorshipService.getUpdatedAt();

        actualWorshipService.deactivate();

        Assertions.assertNotNull(actualWorshipService.getId());
        Assertions.assertFalse(actualWorshipService.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipService.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipService.getUpdatedAt()));
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given an inactive worship service, when call activate, should receive o k")
    void testGivenAnInactiveWorshipServiceWhenCallActivateShouldReceiveOK() {
        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false);

        Assertions.assertFalse(actualWorshipService.isActive());
        Assertions.assertNotNull(actualWorshipService.getDeletedAt());

        final var actualCreatedAt = actualWorshipService.getCreatedAt();
        final var actualUpdatedAt = actualWorshipService.getUpdatedAt();

        actualWorshipService.activate();

        Assertions.assertNotNull(actualWorshipService.getId());
        Assertions.assertTrue(actualWorshipService.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipService.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipService.getUpdatedAt()));
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given an already deactivated worship service, when call deactivate, should keep same deleted at")
    void testGivenAnAlreadyDeactivatedWorshipServiceWhenCallDeactivateShouldKeepSameDeletedAt() {
        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false);
        final var expectedDeletedAt = actualWorshipService.getDeletedAt();

        actualWorshipService.deactivate();

        Assertions.assertFalse(actualWorshipService.isActive());
        Assertions.assertEquals(expectedDeletedAt, actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid worship service, when call update with valid description, should receive worship service updated")
    void testGivenAValidWorshipServiceWhenCallUpdateWithValidDescriptionShouldReceiveWorshipServiceUpdated() {
        final var expectedDescription = WorshipServiceFixture.ALT_DESCRIPTION;

        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var actualCreatedAt = actualWorshipService.getCreatedAt();
        final var actualUpdatedAt = actualWorshipService.getUpdatedAt();

        actualWorshipService.update(expectedDescription);

        Assertions.assertNotNull(actualWorshipService.getId());
        Assertions.assertEquals(expectedDescription, actualWorshipService.getDescription());
        Assertions.assertTrue(actualWorshipService.isActive());
        Assertions.assertEquals(actualCreatedAt, actualWorshipService.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualWorshipService.getUpdatedAt()));
        Assertions.assertNull(actualWorshipService.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid worship service, when call update with null description, should receive notification exception")
    void testGivenAValidWorshipServiceWhenCallUpdateWithNullDescriptionShouldReceiveNotificationException() {
        final String expectedDescription = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_NULL;

        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipService.update(expectedDescription);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid worship service, when call update with empty description, should receive notification exception")
    void testGivenAValidWorshipServiceWhenCallUpdateWithEmptyDescriptionShouldReceiveNotificationException() {
        final var expectedDescription = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_EMPTY;

        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipService.update(expectedDescription);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid worship service, when call update with description longer than maximum, should receive notification exception")
    void testGivenAValidWorshipServiceWhenCallUpdateWithDescriptionLongerThanMaximumShouldReceiveNotificationException() {
        final var expectedDescription = "a".repeat(51);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.DESCRIPTION_LENGTH;

        final var actualWorshipService = WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualWorshipService.update(expectedDescription);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }
}
