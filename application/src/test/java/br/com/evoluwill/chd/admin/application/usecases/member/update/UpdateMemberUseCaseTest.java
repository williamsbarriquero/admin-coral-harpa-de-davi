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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;

class UpdateMemberUseCaseTest extends UseCaseTest {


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
    @DisplayName("Given a valid command, when calls update member, should return member id")
    void testGivenAValidCommandWhenCallsUpdateMemberShouldReturnMemberId() {
        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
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
    @DisplayName("Given a valid command with worship departments, when calls update member, should return member id")
    void testGivenAValidCommandWithWorshipDepartmentsWhenCallsUpdateMemberShouldReturnMemberId() {
        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberFixture.DEFAULT_TYPE;
        final var expectedWorshipDepartments = List.of(
                TestIdsFixture.worshipDepartmentId(),
                TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID));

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
    @DisplayName("Given a valid command with inactive member, when calls update member, should return member id")
    void testGivenAValidCommandWithInactiveMemberWhenCallsUpdateMemberShouldReturnMemberId() {
        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedIsActive = false;

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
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
    @DisplayName("Given an invalid name, when calls update member, should return notification exception")
    void testGivenAnInvalidNameWhenCallsUpdateMemberShouldReturnNotificationException() {
        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                null,
                true,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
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
    @DisplayName("Given an invalid name, when calls update member and some worship departments do not exist, should return notification exception")
    void testGivenAnInvalidNameWhenCallsUpdateMemberAndSomeWorshipDepartmentsDoNotExistShouldReturnNotificationException() {
        final var louvor = TestIdsFixture.worshipDepartmentId();
        final var infantil = TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID);
        final var jovens = WorshipDepartmentID.from("789");

        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedWorshipDepartments = List.of(louvor, infantil, jovens);
        final var expectedErrorCount = 2;
        final var expectedErrorMessageOne = "Some worship departments could not be found: 456, 789";
        final var expectedErrorMessageTwo = ValidationFixture.NAME_NULL;

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                null,
                true,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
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
    @DisplayName("Given a command with invalid id, when calls update member, should return not found")
    void testGivenACommandWithInvalidIdWhenCallsUpdateMemberShouldReturnNotFound() {
        final var expectedId = TestIdsFixture.memberId();
        final var expectedErrorMessage = TestMessagesFixture.memberNotFoundMessage();

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                MemberFixture.NAME,
                true,
                MemberFixture.PHONE,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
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
    @DisplayName("Given an invalid null phone, when calls update member, should return notification exception")
    void testGivenAnInvalidNullPhoneWhenCallsUpdateMemberShouldReturnNotificationException() {
        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'phone' should not be null";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                MemberFixture.NAME,
                true,
                null,
                MemberFixture.BIRTH_DATE,
                MemberFixture.DEFAULT_TYPE,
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
    @DisplayName("Given an invalid future birth date, when calls update member, should return notification exception")
    void testGivenAnInvalidFutureBirthDateWhenCallsUpdateMemberShouldReturnNotificationException() {
        final var aMember = MemberFixture.newDefaultMember();

        final var expectedId = aMember.getId();
        final var expectedErrorCount = 1;
        final var expectedErrorMessage = "'birthDate' should not be in the future";

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                MemberFixture.NAME,
                true,
                MemberFixture.PHONE,
                LocalDate.now().plusDays(1),
                MemberFixture.DEFAULT_TYPE,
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
