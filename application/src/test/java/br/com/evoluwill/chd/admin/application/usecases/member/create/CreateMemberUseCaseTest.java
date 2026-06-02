package br.com.evoluwill.chd.admin.application.usecases.member.create;

import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;

class CreateMemberUseCaseTest extends UseCaseTest {

        private static final String VALID_NAME = "John Doe";
        private static final String VALID_PHONE = "11999999999";
        private static final LocalDate VALID_BIRTH_DATE = LocalDate.of(1990, 1, 1);
        private static final MemberType VALID_MEMBER_TYPE = MemberType.COMPONENT;

        @InjectMocks
        private DefaultCreateMemberUseCase useCase;

        @Mock
        private WorshipDepartmentGateway worshipDepartmentGateway;

        @Mock
        private MemberGateway memberGateway;

        @Override
        protected List<Object> getMocks() {
                return List.of(worshipDepartmentGateway, memberGateway);
        }

        @Test
        void givenAValidCommand_whenCallsCreateMember_shouldReturnMemberId() {
                final var expectedName = VALID_NAME;
                final var expectedPhone = VALID_PHONE;
                final var expectedBirthDate = VALID_BIRTH_DATE;
                final var expectedIsActive = true;
                final var expectedMemberType = VALID_MEMBER_TYPE;
                final var expectedWorshipDepartments = List.<String>of();

                final var aCommand = CreateMemberCommand.with(
                                expectedName,
                                expectedIsActive,
                                expectedPhone,
                                expectedBirthDate,
                                expectedMemberType,
                                expectedWorshipDepartments);

                when(memberGateway.create(any()))
                                .thenAnswer(returnsFirstArg());

                final var actualOutput = useCase.execute(aCommand);

                Assertions.assertNotNull(actualOutput);
                Assertions.assertNotNull(actualOutput.id());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(1))
                                .create(argThat(aMember -> Objects.equals(expectedName, aMember.getName())
                                                && Objects.equals(expectedPhone, aMember.getPhone())
                                                && Objects.equals(expectedBirthDate, aMember.getBirthDate())
                                                && Objects.equals(expectedIsActive, aMember.isActive())
                                                && Objects.equals(expectedMemberType, aMember.getType())
                                                && Objects.equals(List.of(), aMember.getWorshipDepartments())
                                                && Objects.nonNull(aMember.getId())
                                                && Objects.nonNull(aMember.getCreatedAt())
                                                && Objects.nonNull(aMember.getUpdatedAt())
                                                && Objects.isNull(aMember.getDeletedAt())));
        }

        @Test
        void givenAValidCommandWithWorshipDepartments_whenCallsCreateMember_shouldReturnMemberId() {
                final var expectedName = VALID_NAME;
                final var expectedPhone = VALID_PHONE;
                final var expectedBirthDate = VALID_BIRTH_DATE;
                final var expectedIsActive = true;
                final var expectedMemberType = VALID_MEMBER_TYPE;
                final var expectedWorshipDepartments = List.of(
                                WorshipDepartmentID.from("123"),
                                WorshipDepartmentID.from("456"));

                final var aCommand = CreateMemberCommand.with(
                                expectedName,
                                expectedIsActive,
                                expectedPhone,
                                expectedBirthDate,
                                expectedMemberType,
                                asString(expectedWorshipDepartments));

                when(worshipDepartmentGateway.existsByIds(any()))
                                .thenReturn(expectedWorshipDepartments);

                when(memberGateway.create(any()))
                                .thenAnswer(returnsFirstArg());

                final var actualOutput = useCase.execute(aCommand);

                Assertions.assertNotNull(actualOutput);
                Assertions.assertNotNull(actualOutput.id());

                Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(expectedWorshipDepartments);
                Mockito.verify(memberGateway, times(1))
                                .create(argThat(aMember -> Objects.equals(expectedName, aMember.getName())
                                                && Objects.equals(expectedPhone, aMember.getPhone())
                                                && Objects.equals(expectedBirthDate, aMember.getBirthDate())
                                                && Objects.equals(expectedIsActive, aMember.isActive())
                                                && Objects.equals(expectedMemberType, aMember.getType())
                                                && Objects.equals(expectedWorshipDepartments,
                                                                aMember.getWorshipDepartments())
                                                && Objects.nonNull(aMember.getId())));
        }

        @Test
        void givenAValidCommandWithInactiveMember_whenCallsCreateMember_shouldReturnMemberId() {
                final var expectedName = VALID_NAME;
                final var expectedPhone = VALID_PHONE;
                final var expectedBirthDate = VALID_BIRTH_DATE;
                final var expectedIsActive = false;
                final var expectedMemberType = VALID_MEMBER_TYPE;

                final var aCommand = CreateMemberCommand.with(
                                expectedName,
                                expectedIsActive,
                                expectedPhone,
                                expectedBirthDate,
                                expectedMemberType,
                                List.of());

                when(memberGateway.create(any()))
                                .thenAnswer(returnsFirstArg());

                final var actualOutput = useCase.execute(aCommand);

                Assertions.assertNotNull(actualOutput);
                Assertions.assertNotNull(actualOutput.id());

                Mockito.verify(memberGateway, times(1))
                                .create(argThat(aMember -> Objects.equals(expectedIsActive, aMember.isActive())
                                                && Objects.nonNull(aMember.getDeletedAt())));
        }

        @Test
        void givenAnInvalidEmptyName_whenCallsCreateMember_shouldReturnDomainException() {
                final var expectedErrorMessage = "'name' should not be empty";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                " ",
                                true,
                                VALID_PHONE,
                                VALID_BIRTH_DATE,
                                VALID_MEMBER_TYPE,
                                List.of());

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAnInvalidNullName_whenCallsCreateMember_shouldReturnDomainException() {
                final var expectedErrorMessage = "'name' should not be null";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                null,
                                true,
                                VALID_PHONE,
                                VALID_BIRTH_DATE,
                                VALID_MEMBER_TYPE,
                                List.of());

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAnInvalidNullPhone_whenCallsCreateMember_shouldReturnDomainException() {
                final var expectedErrorMessage = "'phone' should not be null";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                VALID_NAME,
                                true,
                                null,
                                VALID_BIRTH_DATE,
                                VALID_MEMBER_TYPE,
                                List.of());

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAnInvalidEmptyPhone_whenCallsCreateMember_shouldReturnDomainException() {
                final var expectedErrorMessage = "'phone' should not be empty";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                VALID_NAME,
                                true,
                                " ",
                                VALID_BIRTH_DATE,
                                VALID_MEMBER_TYPE,
                                List.of());

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAnInvalidNullBirthDate_whenCallsCreateMember_shouldReturnDomainException() {
                final var expectedErrorMessage = "'birthDate' should not be null";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                VALID_NAME,
                                true,
                                VALID_PHONE,
                                null,
                                VALID_MEMBER_TYPE,
                                List.of());

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAnInvalidFutureBirthDate_whenCallsCreateMember_shouldReturnDomainException() {
                final var expectedErrorMessage = "'birthDate' should not be in the future";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                VALID_NAME,
                                true,
                                VALID_PHONE,
                                LocalDate.now().plusDays(1),
                                VALID_MEMBER_TYPE,
                                List.of());

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAValidCommand_whenCallsCreateMemberAndSomeWorshipDepartmentsDoNotExist_shouldReturnDomainException() {
                final var louvor = WorshipDepartmentID.from("123");
                final var infantil = WorshipDepartmentID.from("456");
                final var jovens = WorshipDepartmentID.from("789");

                final var expectedWorshipDepartments = List.of(louvor, infantil, jovens);
                final var expectedErrorMessage = "Some categories could not be found: 456, 789";
                final var expectedErrorCount = 1;

                when(worshipDepartmentGateway.existsByIds(any()))
                                .thenReturn(List.of(louvor));

                final var aCommand = CreateMemberCommand.with(
                                VALID_NAME,
                                true,
                                VALID_PHONE,
                                VALID_BIRTH_DATE,
                                VALID_MEMBER_TYPE,
                                asString(expectedWorshipDepartments));

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

                Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }

        @Test
        void givenAnInvalidName_whenCallsCreateMemberAndSomeWorshipDepartmentsDoNotExist_shouldReturnDomainException() {
                final var louvor = WorshipDepartmentID.from("123");
                final var infantil = WorshipDepartmentID.from("456");
                final var jovens = WorshipDepartmentID.from("789");

                final var expectedWorshipDepartments = List.of(louvor, infantil, jovens);
                final var expectedErrorMessageOne = "Some categories could not be found: 456, 789";
                final var expectedErrorMessageTwo = "'name' should not be empty";
                final var expectedErrorCount = 2;

                when(worshipDepartmentGateway.existsByIds(any()))
                                .thenReturn(List.of(louvor));

                final var aCommand = CreateMemberCommand.with(
                                " ",
                                true,
                                VALID_PHONE,
                                VALID_BIRTH_DATE,
                                VALID_MEMBER_TYPE,
                                asString(expectedWorshipDepartments));

                final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
                        useCase.execute(aCommand);
                });

                Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
                Assertions.assertEquals(expectedErrorMessageOne, actualException.getErrors().get(0).message());
                Assertions.assertEquals(expectedErrorMessageTwo, actualException.getErrors().get(1).message());

                Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(any());
                Mockito.verify(memberGateway, times(0)).create(any());
        }
}
