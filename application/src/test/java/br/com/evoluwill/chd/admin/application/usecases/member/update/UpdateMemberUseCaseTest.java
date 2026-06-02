package br.com.evoluwill.chd.admin.application.usecases.member.update;

import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

class UpdateMemberUseCaseTest extends UseCaseTest {

    private static final String VALID_NAME = "John Doe";
    private static final String VALID_PHONE = "11999999999";
    private static final LocalDate VALID_BIRTH_DATE = LocalDate.of(1990, 1, 1);
    private static final MemberType VALID_MEMBER_TYPE = MemberType.COMPONENT;

    @InjectMocks
    private DefaultUpdateMemberUseCase useCase;

    @Mock
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Mock
    private MemberGateway memberGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipDepartmentGateway, memberGateway);
    }

    @Test
    void givenAValidCommand_whenCallsUpdateMember_shouldReturnMemberId() {
        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedName = "Jane Doe";
        final var expectedPhone = "11888888888";
        final var expectedBirthDate = LocalDate.of(1985, 5, 20);
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        when(memberGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(memberGateway, times(1)).update(argThat(anUpdatedMember ->
                Objects.equals(expectedId, anUpdatedMember.getId())
                        && Objects.equals(expectedName, anUpdatedMember.getName())
                        && Objects.equals(expectedPhone, anUpdatedMember.getPhone())
                        && Objects.equals(expectedBirthDate, anUpdatedMember.getBirthDate())
                        && Objects.equals(expectedIsActive, anUpdatedMember.isActive())
                        && Objects.equals(expectedMemberType, anUpdatedMember.getType())
                        && Objects.equals(expectedWorshipDepartments, anUpdatedMember.getWorshipDepartments())
                        && Objects.equals(aMember.getCreatedAt(), anUpdatedMember.getCreatedAt())
                        && aMember.getUpdatedAt().isBefore(anUpdatedMember.getUpdatedAt())
                        && Objects.isNull(anUpdatedMember.getDeletedAt())));
    }

    @Test
    void givenAValidCommandWithWorshipDepartments_whenCallsUpdateMember_shouldReturnMemberId() {
        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedName = "Jane Doe";
        final var expectedPhone = VALID_PHONE;
        final var expectedBirthDate = VALID_BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = VALID_MEMBER_TYPE;
        final var expectedWorshipDepartments = List.of(
                WorshipDepartmentID.from("123"),
                WorshipDepartmentID.from("456"));

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        when(worshipDepartmentGateway.existsByIds(any()))
                .thenReturn(expectedWorshipDepartments);

        when(memberGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(eq(expectedWorshipDepartments));
        Mockito.verify(memberGateway, times(1)).update(argThat(anUpdatedMember ->
                Objects.equals(expectedWorshipDepartments, anUpdatedMember.getWorshipDepartments())));
    }

    @Test
    void givenAValidCommandWithInactiveMember_whenCallsUpdateMember_shouldReturnMemberId() {
        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedName = "Jane Doe";
        final var expectedIsActive = false;

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                VALID_MEMBER_TYPE,
                List.of());

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        when(memberGateway.update(any()))
                .thenAnswer(returnsFirstArg());

        Assertions.assertTrue(aMember.isActive());
        Assertions.assertNull(aMember.getDeletedAt());

        final var actualOutput = useCase.execute(aCommand);

        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        Mockito.verify(memberGateway, times(1)).update(argThat(anUpdatedMember ->
                Objects.equals(expectedIsActive, anUpdatedMember.isActive())
                        && Objects.nonNull(anUpdatedMember.getDeletedAt())));
    }

    @Test
    void givenAnInvalidName_whenCallsUpdateMember_shouldReturnNotificationException() {
        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'name' should not be null";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                null,
                true,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                VALID_MEMBER_TYPE,
                List.of());

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
        Mockito.verify(memberGateway, times(0)).update(any());
    }

    @Test
    void givenAnInvalidName_whenCallsUpdateMemberAndSomeWorshipDepartmentsDoNotExist_shouldReturnNotificationException() {
        final var louvor = WorshipDepartmentID.from("123");
        final var infantil = WorshipDepartmentID.from("456");
        final var jovens = WorshipDepartmentID.from("789");

        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedWorshipDepartments = List.of(louvor, infantil, jovens);
        final var expectedErrorCount = 2;
        final var expectedErrorMessageOne = "Some worship departments could not be found: 456, 789";
        final var expectedErrorMessageTwo = "'name' should not be null";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                null,
                true,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                VALID_MEMBER_TYPE,
                asString(expectedWorshipDepartments));

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        when(worshipDepartmentGateway.existsByIds(any()))
                .thenReturn(List.of(louvor));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessageOne, actualException.getErrors().get(0).message());
        Assertions.assertEquals(expectedErrorMessageTwo, actualException.getErrors().get(1).message());

        Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(eq(expectedWorshipDepartments));
        Mockito.verify(memberGateway, times(0)).update(any());
    }

    @Test
    void givenACommandWithInvalidId_whenCallsUpdateMember_shouldReturnNotFound() {
        final var expectedId = MemberID.from("123");
        final var expectedErrorMessage = "Member with ID 123 was not found";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                VALID_NAME,
                true,
                VALID_PHONE,
                VALID_BIRTH_DATE,
                VALID_MEMBER_TYPE,
                List.of());

        when(memberGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
        Mockito.verify(memberGateway, times(0)).update(any());
    }

    @Test
    void givenAnInvalidNullPhone_whenCallsUpdateMember_shouldReturnNotificationException() {
        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be null";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                VALID_NAME,
                true,
                null,
                VALID_BIRTH_DATE,
                VALID_MEMBER_TYPE,
                List.of());

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(memberGateway, times(0)).update(any());
    }

    @Test
    void givenAnInvalidFutureBirthDate_whenCallsUpdateMember_shouldReturnNotificationException() {
        final var aMember = Member.newMember(VALID_NAME, VALID_PHONE, VALID_BIRTH_DATE, true, VALID_MEMBER_TYPE);

        final var expectedId = aMember.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be in the future";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                VALID_NAME,
                true,
                VALID_PHONE,
                LocalDate.now().plusDays(1),
                VALID_MEMBER_TYPE,
                List.of());

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(Member.with(aMember)));

        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
        Mockito.verify(memberGateway, times(0)).update(any());
    }
}
