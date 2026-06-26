package br.com.evoluwill.chd.admin.application.member.create;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberCommand;
import br.com.evoluwill.chd.admin.application.usecases.member.create.CreateMemberUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;

@IntegrationTest
class CreateMemberUseCaseIT {

    @MockitoSpyBean
    private CreateMemberUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private MemberGateway memberGateway;

    @MockitoSpyBean
    private MemberRepository memberRepository;

    @Test
    @DisplayName("Given a valid command, when calls create member, should return member id")
    void testGivenAValidCommandWhenCallsCreateMemberShouldReturnMemberId() {
        // given
        final var coral = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral.getId());

        final var aCommand = CreateMemberCommand.with(
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        // when
        final var actualOutput = useCase.execute(aCommand);

        // then
        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualMember = memberRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                        .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid command without worship departments, when calls create member, should return member id")
    void testGivenAValidCommandWithoutWorshipDepartmentsWhenCallsCreateMemberShouldReturnMemberId() {
        // given
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aCommand = CreateMemberCommand.with(expectedName, expectedIsActive,
                expectedPhone, expectedBirthDate, expectedMemberType,
                asString(expectedWorshipDepartments));

        // when
        final var actualOutput = useCase.execute(aCommand);

        // then
        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualMember = memberRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                        .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid command with inactive member, when calls create member, should return member id")
    void testGivenAValidCommandWithInactiveMemberWhenCallsCreateMemberShouldReturnMemberId() {
        // given
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var aCommand = CreateMemberCommand.with(
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        // when
        final var actualOutput = useCase.execute(aCommand);

        // then
        Assertions.assertNotNull(actualOutput);
        Assertions.assertNotNull(actualOutput.id());

        final var actualMember = memberRepository.findById(actualOutput.id()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                        .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertNotNull(actualMember.getCreatedAt());
        Assertions.assertNotNull(actualMember.getUpdatedAt());
        Assertions.assertNotNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a invalid empty name, when calls create member, should return domain exception")
    void testGivenAInvalidEmptyNameWhenCallsCreateMemberShouldReturnDomainException() {
        // given
        final var expectedName = " ";
        final var expectedIsActive = true;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var expectedErrorMessage = ValidationFixture.NAME_EMPTY;
        final var expectedErrorCount = 1;

        final var aCommand = CreateMemberCommand.with(
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        // when
        final var actualException = Assertions.assertThrows(NotificationException.class,
                () -> useCase.execute(aCommand));

        // then
        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
        Mockito.verify(memberGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given a invalid null name, when calls create member, should return domain exception")
    void testGivenAInvalidNullNameWhenCallsCreateMemberShouldReturnDomainException() {
        // given
        final String expectedName = null;
        final var expectedIsActive = true;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var expectedErrorMessage = ValidationFixture.NAME_NULL;
        final var expectedErrorCount = 1;

        final var aCommand = CreateMemberCommand.with(
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        // when
        final var actualException = Assertions.assertThrows(NotificationException.class,
                () -> useCase.execute(aCommand));

        // then
        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());
        Mockito.verify(memberGateway, times(0)).create(any());
    }

    @Test
    @DisplayName("Given a invalid name, when calls create member and some worship departments does not exists, should return domain exception")
    void testGivenAInvalidNameWhenCallsCreateMemberAndSomeWorshipDepartmentsDoesNotExistsShouldReturnDomainException() {
        // given
        final var coral = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var infantil = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_INFANTIL, true));
        final var jovens = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Jovens", true));

        final var expectName = " ";
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var worshipDepartmentsWithInvalidIds = List.of(
                coral.getId(),
                infantil.getId(),
                jovens.getId(),
                TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID),
                WorshipDepartmentID.from("789"));

        final var expectedErrorMessageOne = "Some categories could not be found: 456, 789";
        final var expectedErrorMessageTwo = ValidationFixture.NAME_EMPTY;
        final var expectedErrorCount = 2;

        final var aCommand = CreateMemberCommand.with(
                expectName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(worshipDepartmentsWithInvalidIds));

        // when
        final var actualException = Assertions.assertThrows(NotificationException.class,
                () -> useCase.execute(aCommand));

        // then
        Assertions.assertNotNull(actualException);
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessageOne, actualException.getErrors().get(0).message());
        Assertions.assertEquals(expectedErrorMessageTwo, actualException.getErrors().get(1).message());

        Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(worshipDepartmentsWithInvalidIds);
        Mockito.verify(memberGateway, times(0)).create(any());
    }

    private List<String> asString(final List<WorshipDepartmentID> worshipDepartments) {
        return worshipDepartments.stream()
                .map(WorshipDepartmentID::getValue)
                .toList();
    }
}
