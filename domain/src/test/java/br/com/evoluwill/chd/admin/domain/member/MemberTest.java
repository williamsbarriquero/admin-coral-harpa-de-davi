package br.com.evoluwill.chd.admin.domain.member;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import br.com.evoluwill.chd.admin.domain.UnitTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

public class MemberTest extends UnitTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_PHONE = "11999999999";
    private static final LocalDate VALID_BIRTH_DATE = LocalDate.of(1990, 1, 1);

    @Test
    void givenValidParams_whenCallNewMember_shouldInstantiateAMember() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenValidParamsWithInactive_whenCallNewMember_shouldInstantiateAMember() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenNullMemberType_whenCallNewMember_shouldInstantiateAMemberWithDefaultType() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenInvalidNullName_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final String expectedName = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, VALID_PHONE, VALID_BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidEmptyName_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final var expectedName = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be empty";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, VALID_PHONE, VALID_BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidNameWithLengthLessThanMinimum_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final var expectedName = "ab";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, VALID_PHONE, VALID_BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidNameWithLengthGreaterThan255_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final var expectedName = """
                Gostaria de enfatizar que o consenso sobre a necessidade de qualificação auxilia a preparação e a
                composição das posturas dos órgãos dirigentes com relação às suas atribuições.
                Do mesmo modo, a estrutura atual da organização apresenta tendências no sentido de aprovar a
                manutenção das novas proposições.
                """;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(expectedName, VALID_PHONE, VALID_BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidNullPhone_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final String expectedPhone = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be null";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(VALID_NAME, expectedPhone, VALID_BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidEmptyPhone_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final var expectedPhone = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be empty";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(VALID_NAME, expectedPhone, VALID_BIRTH_DATE, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidNullBirthDate_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final LocalDate expectedBirthDate = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be null";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(VALID_NAME, VALID_PHONE, expectedBirthDate, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenInvalidFutureBirthDate_whenCallNewMemberAndValidate_shouldReceiveAError() {
        final var expectedBirthDate = LocalDate.now().plusDays(1);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be in the future";

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            Member.newMember(VALID_NAME, VALID_PHONE, expectedBirthDate, true, MemberType.COMPONENT);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenValidParams_whenCallWithFactory_shouldInstantiateAMember() {
        final var expectedId = MemberID.from("member-id");
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenValidMember_whenCallWithCopyFactory_shouldInstantiateACopy() {
        final var expectedMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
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
    void givenAnActiveMember_whenCallDeactivate_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAnInactiveMember_whenCallActivate_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAnAlreadyDeactivatedMember_whenCallDeactivate_shouldKeepSameDeletedAt() {
        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                false,
                MemberType.COMPONENT);
        final var expectedDeletedAt = actualMember.getDeletedAt();

        actualMember.deactivate();

        Assertions.assertFalse(actualMember.isActive());
        Assertions.assertEquals(expectedDeletedAt, actualMember.getDeletedAt());
    }

    @Test
    void givenAValidInactiveMember_whenCallUpdateWithActivate_shouldReceiveMemberUpdated() {
        final var expectedName = "Jane Doe";
        final var expectedPhone = "11888888888";
        final var expectedBirthDate = LocalDate.of(1985, 5, 20);
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.ASSISTANT_LEADER;
        final var expectedWorshipDepartments = List.of(WorshipDepartmentID.from("dept-1"));

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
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
    void givenAValidActiveMember_whenCallUpdateWithInactivate_shouldReceiveMemberUpdated() {
        final var expectedName = "Jane Doe";
        final var expectedPhone = "11888888888";
        final var expectedBirthDate = LocalDate.of(1985, 5, 20);
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.SECRETARY;
        final var expectedWorshipDepartments = List.of(WorshipDepartmentID.from("dept-1"));

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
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
    void givenAValidMember_whenCallUpdateWithEmptyName_shouldReceiveNotificationException() {
        final var expectedName = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be empty";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                false,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    VALID_PHONE,
                    VALID_BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithNullName_shouldReceiveNotificationException() {
        final String expectedName = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                false,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    VALID_PHONE,
                    VALID_BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithNullPhone_shouldReceiveNotificationException() {
        final String expectedPhone = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be null";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    VALID_NAME,
                    expectedPhone,
                    VALID_BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithFutureBirthDate_shouldReceiveNotificationException() {
        final var expectedBirthDate = LocalDate.now().plusDays(1);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be in the future";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    VALID_NAME,
                    VALID_PHONE,
                    expectedBirthDate,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithEmptyPhone_shouldReceiveNotificationException() {
        final var expectedPhone = " ";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be empty";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    VALID_NAME,
                    expectedPhone,
                    VALID_BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithNullBirthDate_shouldReceiveNotificationException() {
        final LocalDate expectedBirthDate = null;
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be null";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    VALID_NAME,
                    VALID_PHONE,
                    expectedBirthDate,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithNameShorterThanMinimum_shouldReceiveNotificationException() {
        final var expectedName = "ab";
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    VALID_PHONE,
                    VALID_BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidMember_whenCallUpdateWithNameLongerThanMaximum_shouldReceiveNotificationException() {
        final var expectedName = "a".repeat(256);
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' must be between 3 and 255 characters";

        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            actualMember.update(
                    expectedName,
                    VALID_PHONE,
                    VALID_BIRTH_DATE,
                    true,
                    MemberType.COMPONENT,
                    new ArrayList<>());
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());
    }

    @Test
    void givenAValidEmptyWorshipDepartmentsMember_whenCallAddWorshipDepartment_shouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAnInvalidNullAsWorshipDepartmentID_whenCallAddWorshipDepartment_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAValidMemberWithTwoWorshipDepartments_whenCallRemoveWorshipDepartment_shouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAnInvalidNullAsWorshipDepartmentID_whenCallRemoveWorshipDepartment_shouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAValidEmptyWorshipDepartmentsMember_whenCallAddWorshipDepartments_shouldReceiveOK() {
        final var deptOne = WorshipDepartmentID.from("dept-1");
        final var deptTwo = WorshipDepartmentID.from("dept-2");

        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAValidEmptyWorshipDepartmentsMember_whenCallAddWorshipDepartmentsWithEmptyList_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAValidEmptyWorshipDepartmentsMember_whenCallAddWorshipDepartmentsWithNullList_shouldReceiveOK() {
        final var expectedName = VALID_NAME;
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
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
    void givenAValidMember_whenCallGetWorshipDepartments_shouldReturnUnmodifiableList() {
        final var actualMember = Member.newMember(
                VALID_NAME,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                true,
                MemberType.COMPONENT);

        final var actualException = Assertions.assertThrows(UnsupportedOperationException.class, () -> {
            actualMember.getWorshipDepartments().add(WorshipDepartmentID.from("dept-1"));
        });

        Assertions.assertNotNull(actualException);
    }
}
