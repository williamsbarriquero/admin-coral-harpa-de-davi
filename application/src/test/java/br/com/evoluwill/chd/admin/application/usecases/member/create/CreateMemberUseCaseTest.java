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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;

class CreateMemberUseCaseTest extends UseCaseTest {

                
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
        @DisplayName("Given a valid command, when calls create member, should return member id")
        void testGivenAValidCommandWhenCallsCreateMemberShouldReturnMemberId() {
                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
                final var expectedIsActive = true;
                final var expectedMemberType = MemberFixture.DEFAULT_TYPE;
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
        @DisplayName("Given a valid command with worship departments, when calls create member, should return member id")
        void testGivenAValidCommandWithWorshipDepartmentsWhenCallsCreateMemberShouldReturnMemberId() {
                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
                final var expectedIsActive = true;
                final var expectedMemberType = MemberFixture.DEFAULT_TYPE;
                final var expectedWorshipDepartments = List.of(
                                TestIdsFixture.worshipDepartmentId(),
                                TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID));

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
        @DisplayName("Given a valid command with inactive member, when calls create member, should return member id")
        void testGivenAValidCommandWithInactiveMemberWhenCallsCreateMemberShouldReturnMemberId() {
                final var expectedName = MemberFixture.NAME;
                final var expectedPhone = MemberFixture.PHONE;
                final var expectedBirthDate = MemberFixture.BIRTH_DATE;
                final var expectedIsActive = false;
                final var expectedMemberType = MemberFixture.DEFAULT_TYPE;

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
        @DisplayName("Given an invalid empty name, when calls create member, should return domain exception")
        void testGivenAnInvalidEmptyNameWhenCallsCreateMemberShouldReturnDomainException() {
                final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                " ",
                                true,
                                MemberFixture.PHONE,
                                MemberFixture.BIRTH_DATE,
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given an invalid null name, when calls create member, should return domain exception")
        void testGivenAnInvalidNullNameWhenCallsCreateMemberShouldReturnDomainException() {
                final var expectedErrorMessage = ValidationFixture.NAME_NULL;
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                null,
                                true,
                                MemberFixture.PHONE,
                                MemberFixture.BIRTH_DATE,
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given an invalid null phone, when calls create member, should return domain exception")
        void testGivenAnInvalidNullPhoneWhenCallsCreateMemberShouldReturnDomainException() {
                final var expectedErrorMessage = "'phone' should not be null";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                MemberFixture.NAME,
                                true,
                                null,
                                MemberFixture.BIRTH_DATE,
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given an invalid empty phone, when calls create member, should return domain exception")
        void testGivenAnInvalidEmptyPhoneWhenCallsCreateMemberShouldReturnDomainException() {
                final var expectedErrorMessage = "'phone' should not be empty";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                MemberFixture.NAME,
                                true,
                                " ",
                                MemberFixture.BIRTH_DATE,
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given an invalid null birth date, when calls create member, should return domain exception")
        void testGivenAnInvalidNullBirthDateWhenCallsCreateMemberShouldReturnDomainException() {
                final var expectedErrorMessage = "'birthDate' should not be null";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                MemberFixture.NAME,
                                true,
                                MemberFixture.PHONE,
                                null,
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given an invalid future birth date, when calls create member, should return domain exception")
        void testGivenAnInvalidFutureBirthDateWhenCallsCreateMemberShouldReturnDomainException() {
                final var expectedErrorMessage = "'birthDate' should not be in the future";
                final var expectedErrorCount = 1;

                final var aCommand = CreateMemberCommand.with(
                                MemberFixture.NAME,
                                true,
                                MemberFixture.PHONE,
                                LocalDate.now().plusDays(1),
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given a valid command, when calls create member and some worship departments do not exist, should return domain exception")
        void testGivenAValidCommandWhenCallsCreateMemberAndSomeWorshipDepartmentsDoNotExistShouldReturnDomainException() {
                final var louvor = TestIdsFixture.worshipDepartmentId();
                final var infantil = TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID);
                final var jovens = WorshipDepartmentID.from("789");

                final var expectedWorshipDepartments = List.of(louvor, infantil, jovens);
                final var expectedErrorMessage = "Some categories could not be found: 456, 789";
                final var expectedErrorCount = 1;

                when(worshipDepartmentGateway.existsByIds(any()))
                                .thenReturn(List.of(louvor));

                final var aCommand = CreateMemberCommand.with(
                                MemberFixture.NAME,
                                true,
                                MemberFixture.PHONE,
                                MemberFixture.BIRTH_DATE,
                                MemberFixture.DEFAULT_TYPE,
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
        @DisplayName("Given an invalid name, when calls create member and some worship departments do not exist, should return domain exception")
        void testGivenAnInvalidNameWhenCallsCreateMemberAndSomeWorshipDepartmentsDoNotExistShouldReturnDomainException() {
                final var louvor = TestIdsFixture.worshipDepartmentId();
                final var infantil = TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID);
                final var jovens = WorshipDepartmentID.from("789");

                final var expectedWorshipDepartments = List.of(louvor, infantil, jovens);
                final var expectedErrorMessageOne = "Some categories could not be found: 456, 789";
                final var expectedErrorMessageTwo = ValidationFixture.NAME_EMPTY;
                final var expectedErrorCount = 2;

                when(worshipDepartmentGateway.existsByIds(any()))
                                .thenReturn(List.of(louvor));

                final var aCommand = CreateMemberCommand.with(
                                " ",
                                true,
                                MemberFixture.PHONE,
                                MemberFixture.BIRTH_DATE,
                                MemberFixture.DEFAULT_TYPE,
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
