package br.com.evoluwill.chd.admin.domain.member;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.com.evoluwill.chd.admin.domain.UnitTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;

public class MemberTest extends UnitTest {

    @Test
    @DisplayName("Given valid params, when call new member, should instantiate a member")
    void testGivenValidParamsWhenCallNewMemberShouldInstantiateAMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = 0;

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType);

        Assertions.assertNotNull(actualMember);
        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments().size());
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given valid params with inactive, when call new member, should instantiate a member")
    void testGivenValidParamsWithInactiveWhenCallNewMemberShouldInstantiateAMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = 0;

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType);

        Assertions.assertNotNull(actualMember);
        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments().size());
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNotNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given null member type, when call new member, should instantiate a member with default type")
    void testGivenNullMemberTypeWhenCallNewMemberShouldInstantiateAMemberWithDefaultType() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                null);

        Assertions.assertNotNull(actualMember);
        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(actualMember.getWorshipDepartments().isEmpty());
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given invalid null name, when call new member and validate, should receive a error")
    void testGivenInvalidNullNameWhenCallNewMemberAndValidateShouldReceiveAError() {
        final String expectedName = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid empty name, when call new member and validate, should receive a error")
    void testGivenInvalidEmptyNameWhenCallNewMemberAndValidateShouldReceiveAError() {
        final var expectedName = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid name with length less than minimum, when call new member and validate, should receive a error")
    void testGivenInvalidNameWithLengthLessThanMinimumWhenCallNewMemberAndValidateShouldReceiveAError() {
        final var expectedName = "ab";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid name with length greater than255, when call new member and validate, should receive a error")
    void testGivenInvalidNameWithLengthGreaterThan255WhenCallNewMemberAndValidateShouldReceiveAError() {
        final var expectedName = """
                Gostaria de enfatizar que o consenso sobre a necessidade de qualificação auxilia a preparação e a
                composição das posturas dos órgãos dirigentes com relação às suas atribuições.
                Do mesmo modo, a estrutura atual da organização apresenta tendências no sentido de aprovar a
                manutenção das novas proposições.
                """;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, MemberFixture.PHONE, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid null phone, when call new member and validate, should receive a error")
    void testGivenInvalidNullPhoneWhenCallNewMemberAndValidateShouldReceiveAError() {
        final String expectedPhone = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be null";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(MemberFixture.NAME, expectedPhone, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid empty phone, when call new member and validate, should receive a error")
    void testGivenInvalidEmptyPhoneWhenCallNewMemberAndValidateShouldReceiveAError() {
        final var expectedPhone = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be empty";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(MemberFixture.NAME, expectedPhone, MemberFixture.BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid null birth date, when call new member and validate, should receive a error")
    void testGivenInvalidNullBirthDateWhenCallNewMemberAndValidateShouldReceiveAError() {
        final LocalDate expectedBirthDate = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be null";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(MemberFixture.NAME, MemberFixture.PHONE, expectedBirthDate, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given invalid future birth date, when call new member and validate, should receive a error")
    void testGivenInvalidFutureBirthDateWhenCallNewMemberAndValidateShouldReceiveAError() {
        final var expectedBirthDate = LocalDate.now().plusDays(1);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be in the future";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(MemberFixture.NAME, MemberFixture.PHONE, expectedBirthDate, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given valid params, when call with factory, should instantiate a member")
    void testGivenValidParamsWhenCallWithFactoryShouldInstantiateAMember() {
        final var expectedId = MemberID.from("member-id");
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.SECRETARY;
        final var expectedWorshipDepartments = List.of(WorshipDepartmentID.from("dept-1"));
        final var expectedCreatedAt = Instant.parse("2024-01-01T00:00:00Z");
        final var expectedUpdatedAt = Instant.parse("2024-01-02T00:00:00Z");

        final var actualMember = Member.with(
                expectedId,
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments,
                expectedCreatedAt,
                expectedUpdatedAt,
                null);

        Assertions.assertNotNull(actualMember);
        Assertions.assertEquals(expectedId, actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(expectedCreatedAt, actualMember.getCreatedAt());
        Assertions.assertEquals(expectedUpdatedAt, actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given valid member, when call with copy factory, should instantiate a copy")
    void testGivenValidMemberWhenCallWithCopyFactoryShouldInstantiateACopy() {
        final var expectedMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.LEADER);
        expectedMember.addWorshipDepartment(WorshipDepartmentID.from("dept-1"));

        final var actualCopy = Member.with(expectedMember);

        Assertions.assertNotNull(actualCopy);
        Assertions.assertEquals(expectedMember.getId(), actualCopy.getId());
        Assertions.assertEquals(expectedMember.getName(), actualCopy.getName());
        Assertions.assertEquals(expectedMember.getPhone(), actualCopy.getPhone());
        Assertions.assertEquals(expectedMember.getBirthDate(), actualCopy.getBirthDate());
        Assertions.assertEquals(expectedMember.isActive(), actualCopy.isActive());
        Assertions.assertEquals(expectedMember.getType(), actualCopy.getType());
        Assertions.assertEquals(expectedMember.getWorshipDepartments(), actualCopy.getWorshipDepartments());
        Assertions.assertEquals(expectedMember.getCreatedAt(), actualCopy.getCreatedAt());
        Assertions.assertEquals(expectedMember.getUpdatedAt(), actualCopy.getUpdatedAt());
        Assertions.assertEquals(expectedMember.getDeletedAt(), actualCopy.getDeletedAt());
    }

    @Test
    @DisplayName("Given an active member, when call deactivate, should receive o k")
    void testGivenAnActiveMemberWhenCallDeactivateShouldReceiveOK() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = false;
        final var expectedWorshipDepartments = 0;

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                true,
                MemberType.COMPONENT);

        Assertions.assertNotNull(actualMember);
        Assertions.assertTrue(actualMember.isActive());
        Assertions.assertNull(actualMember.getDeletedAt());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.deactivate();

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments().size());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNotNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given an inactive member, when call activate, should receive o k")
    void testGivenAnInactiveMemberWhenCallActivateShouldReceiveOK() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = 0;

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                false,
                MemberType.COMPONENT);

        Assertions.assertNotNull(actualMember);
        Assertions.assertFalse(actualMember.isActive());
        Assertions.assertNotNull(actualMember.getDeletedAt());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.activate();

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments().size());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given an already deactivated member, when call deactivate, should keep same deleted at")
    void testGivenAnAlreadyDeactivatedMemberWhenCallDeactivateShouldKeepSameDeletedAt() {
        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                false,
                MemberType.COMPONENT);
        final var expectedDeletedAt = actualMember.getDeletedAt();

        actualMember.deactivate();

        Assertions.assertFalse(actualMember.isActive());
        Assertions.assertEquals(expectedDeletedAt, actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid inactive member, when call update with activate, should receive member updated")
    void testGivenAValidInactiveMemberWhenCallUpdateWithActivateShouldReceiveMemberUpdated() {
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.ASSISTANT_LEADER;
        final var expectedWorshipDepartments = List.of(WorshipDepartmentID.from("dept-1"));

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                false,
                MemberType.COMPONENT);

        Assertions.assertNotNull(actualMember);
        Assertions.assertFalse(actualMember.isActive());
        Assertions.assertNotNull(actualMember.getDeletedAt());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.update(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid active member, when call update with inactivate, should receive member updated")
    void testGivenAValidActiveMemberWhenCallUpdateWithInactivateShouldReceiveMemberUpdated() {
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.SECRETARY;
        final var expectedWorshipDepartments = List.of(WorshipDepartmentID.from("dept-1"));

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.LEADER);

        Assertions.assertNotNull(actualMember);
        Assertions.assertTrue(actualMember.isActive());
        Assertions.assertNull(actualMember.getDeletedAt());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.update(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                expectedMemberType,
                expectedWorshipDepartments);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNotNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid member, when call update with empty name, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithEmptyNameShouldReceiveNotificationException() {
        final var expectedName = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                false,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    MemberFixture.PHONE,
                    MemberFixture.BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with null name, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithNullNameShouldReceiveNotificationException() {
        final String expectedName = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                false,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    MemberFixture.PHONE,
                    MemberFixture.BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with null phone, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithNullPhoneShouldReceiveNotificationException() {
        final String expectedPhone = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be null";

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    MemberFixture.NAME,
                    expectedPhone,
                    MemberFixture.BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with future birth date, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithFutureBirthDateShouldReceiveNotificationException() {
        final var expectedBirthDate = LocalDate.now().plusDays(1);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be in the future";

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    MemberFixture.NAME,
                    MemberFixture.PHONE,
                    expectedBirthDate,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with empty phone, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithEmptyPhoneShouldReceiveNotificationException() {
        final var expectedPhone = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be empty";

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    MemberFixture.NAME,
                    expectedPhone,
                    MemberFixture.BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with null birth date, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithNullBirthDateShouldReceiveNotificationException() {
        final LocalDate expectedBirthDate = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be null";

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    MemberFixture.NAME,
                    MemberFixture.PHONE,
                    expectedBirthDate,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with name shorter than minimum, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithNameShorterThanMinimumShouldReceiveNotificationException() {
        final var expectedName = "ab";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    MemberFixture.PHONE,
                    MemberFixture.BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid member, when call update with name longer than maximum, should receive notification exception")
    void testGivenAValidMemberWhenCallUpdateWithNameLongerThanMaximumShouldReceiveNotificationException() {
        final var expectedName = "a".repeat(256);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    MemberFixture.PHONE,
                    MemberFixture.BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    @DisplayName("Given a valid empty worship departments member, when call add worship department, should receive o k")
    void testGivenAValidEmptyWorshipDepartmentsMemberWhenCallAddWorshipDepartmentShouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.of(deptOne, deptTwo);

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);

        Assertions.assertEquals(0, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.addWorshipDepartment(deptOne);
        actualMember.addWorshipDepartment(deptTwo);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given an invalid null as worship department i d, when call add worship department, should receive o k")
    void testGivenAnInvalidNullAsWorshipDepartmentIDWhenCallAddWorshipDepartmentShouldReceiveOK() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = new ArrayList<WorshipDepartmentID>();

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);

        Assertions.assertEquals(0, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.addWorshipDepartment(null);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertEquals(actualUpdatedAt, actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid member with two worship departments, when call remove worship department, should receive o k")
    void testGivenAValidMemberWithTwoWorshipDepartmentsWhenCallRemoveWorshipDepartmentShouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.of(deptTwo);

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);
        actualMember.addWorshipDepartment(deptOne);
        actualMember.addWorshipDepartment(deptTwo);

        Assertions.assertEquals(2, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.removeWorshipDepartment(deptOne);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given an invalid null as worship department i d, when call remove worship department, should receive o k")
    void testGivenAnInvalidNullAsWorshipDepartmentIDWhenCallRemoveWorshipDepartmentShouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.of(deptOne, deptTwo);

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);
        actualMember.addWorshipDepartment(deptOne);
        actualMember.addWorshipDepartment(deptTwo);

        Assertions.assertEquals(2, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.removeWorshipDepartment(null);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertEquals(actualUpdatedAt, actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid empty worship departments member, when call add worship departments, should receive o k")
    void testGivenAValidEmptyWorshipDepartmentsMemberWhenCallAddWorshipDepartmentsShouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.of(deptOne, deptTwo);

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);

        Assertions.assertEquals(0, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.addWorshipDepartments(expectedWorshipDepartments);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertTrue(actualUpdatedAt.isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid empty worship departments member, when call add worship departments with empty list, should receive o k")
    void testGivenAValidEmptyWorshipDepartmentsMemberWhenCallAddWorshipDepartmentsWithEmptyListShouldReceiveOK() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);

        Assertions.assertEquals(0, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.addWorshipDepartments(expectedWorshipDepartments);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertEquals(actualUpdatedAt, actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid empty worship departments member, when call add worship departments with null list, should receive o k")
    void testGivenAValidEmptyWorshipDepartmentsMemberWhenCallAddWorshipDepartmentsWithNullListShouldReceiveOK() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var actualMember = Member.newMember(
                expectedName,
                expectedPhone,
                expectedBirthDate,
                expectedIsActive,
                MemberType.COMPONENT);

        Assertions.assertEquals(0, actualMember.getWorshipDepartments().size());

        final var actualCreatedAt = actualMember.getCreatedAt();
        final var actualUpdatedAt = actualMember.getUpdatedAt();

        actualMember.addWorshipDepartments(null);

        Assertions.assertNotNull(actualMember.getId());
        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedWorshipDepartments, actualMember.getWorshipDepartments());
        Assertions.assertEquals(actualCreatedAt, actualMember.getCreatedAt());
        Assertions.assertEquals(actualUpdatedAt, actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid member, when call get worship departments, should return unmodifiable list")
    void testGivenAValidMemberWhenCallGetWorshipDepartmentsShouldReturnUnmodifiableList() {
        final var actualMember = Member.newMember(
                MemberFixture.NAME,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(UnsupportedOperationException.class, () -> {
            actualMember.getWorshipDepartments().add(WorshipDepartmentID.from("dept-1"));
        });

        Assertions.assertNotNull(actualException);
    }
}
