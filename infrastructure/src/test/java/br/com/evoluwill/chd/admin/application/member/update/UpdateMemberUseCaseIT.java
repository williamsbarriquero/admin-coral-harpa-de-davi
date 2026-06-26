package br.com.evoluwill.chd.admin.application.member.update;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberCommand;
import br.com.evoluwill.chd.admin.application.usecases.member.update.UpdateMemberUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotificationException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.ValidationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;

@IntegrationTest
class UpdateMemberUseCaseIT {

    @MockitoSpyBean
    private UpdateMemberUseCase useCase;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @MockitoSpyBean
    private MemberGateway memberGateway;

    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("Given a valid command, when calls update member, should return member id")
    void testGivenAValidCommandWhenCallsUpdateMemberShouldReturnMemberId() {
        // given
        final var aMember = memberGateway.create(
                MemberFixture.newDefaultMember());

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

        // when
        final var actualOutput = useCase.execute(aCommand);

        // then
        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        final var actualMember = memberRepository.findById(aMember.getId().getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertEquals(aMember.getCreatedAt(), actualMember.getCreatedAt());
        Assertions.assertTrue(aMember.getUpdatedAt().isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid command with worship departments, when calls update member, should return member id")
    void testGivenAValidCommandWithWorshipDepartmentsWhenCallsUpdateMemberShouldReturnMemberId() {
        // given
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var louvor = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));

        final var aMember = memberGateway.create(
                MemberFixture.newDefaultMember());

        final var expectedId = aMember.getId();
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = List.of(coral.getId(), louvor.getId());

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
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
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        final var actualMember = memberRepository.findById(aMember.getId().getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedPhone, actualMember.getPhone());
        Assertions.assertEquals(expectedBirthDate, actualMember.getBirthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.getType());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertEquals(aMember.getCreatedAt(), actualMember.getCreatedAt());
        Assertions.assertTrue(aMember.getUpdatedAt().isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given a valid command with inactive member, when calls update member, should return member id")
    void testGivenAValidCommandWithInactiveMemberWhenCallsUpdateMemberShouldReturnMemberId() {
        // given
        final var aMember = memberGateway.create(
                MemberFixture.newDefaultMember());

        final var expectedId = aMember.getId();
        final var expectedName = MemberFixture.ALT_NAME;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
        final var expectedIsActive = false;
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

        Assertions.assertTrue(aMember.isActive());
        Assertions.assertNull(aMember.getDeletedAt());

        // when
        final var actualOutput = useCase.execute(aCommand);

        // then
        Assertions.assertNotNull(actualOutput);
        Assertions.assertEquals(expectedId.getValue(), actualOutput.id());

        final var actualMember = memberRepository.findById(aMember.getId().getValue()).get();

        Assertions.assertEquals(expectedName, actualMember.getName());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.getWorshipDepartmentIDs().size()
                        && expectedWorshipDepartments
                                .containsAll(actualMember.getWorshipDepartmentIDs()));
        Assertions.assertEquals(aMember.getCreatedAt(), actualMember.getCreatedAt());
        Assertions.assertTrue(aMember.getUpdatedAt().isBefore(actualMember.getUpdatedAt()));
        Assertions.assertNotNull(actualMember.getDeletedAt());
    }

    @Test
    @DisplayName("Given an invalid name, when calls update member, should return notification exception")
    void testGivenAnInvalidNameWhenCallsUpdateMemberShouldReturnNotificationException() {
        // given
        final var aMember = memberGateway.create(
                MemberFixture.newDefaultMember());

        final var expectedId = aMember.getId();
        final String expectedName = null;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedIsActive = true;
        final var expectedWorshipDepartments = List.<WorshipDepartmentID>of();

        final var expectedErrorCount = 1;
        final var expectedErrorMessage = ValidationFixture.NAME_NULL;

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(expectedWorshipDepartments));

        // when
        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        // then
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessage, actualException.getErrors().get(0).message());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));

        Mockito.verify(worshipDepartmentGateway, times(0)).existsByIds(any());

        Mockito.verify(memberGateway, times(0)).update(any());
    }

    @Test
    @DisplayName("Given an invalid name, when calls update member and some worship departments does not exists, should return notification exception")
    void testGivenAnInvalidNameWhenCallsUpdateMemberAndSomeWorshipDepartmentsDoesNotExistsShouldReturnNotificationException() {
        // given
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));
        final var louvor = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_LOUVOR, true));
        final var infantil = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME_INFANTIL, true));
        final var jovens = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment("Jovens", true));

        final var aMember = memberGateway.create(
                MemberFixture.newDefaultMember());

        final var expectedId = aMember.getId();
        final String expectedName = null;
        final var expectedPhone = MemberFixture.ALT_PHONE;
        final var expectedBirthDate = MemberFixture.ALT_BIRTH_DATE;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedIsActive = true;
        final var worshipDepartmentsWithInvalidIds = List.of(
                coral.getId(),
                louvor.getId(),
                infantil.getId(),
                jovens.getId(),
                TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID),
                WorshipDepartmentID.from("789"));

        final var expectedErrorCount = 2;
        final var expectedErrorMessageOne = "Some worship departments could not be found: 456, 789";
        final var expectedErrorMessageTwo = ValidationFixture.NAME_NULL;

        final var aCommand = UpdateMemberCommand.with(
                expectedId.getValue(),
                expectedName,
                expectedIsActive,
                expectedPhone,
                expectedBirthDate,
                expectedMemberType,
                asString(worshipDepartmentsWithInvalidIds));

        // when
        final var actualException = Assertions.assertThrows(NotificationException.class, () -> {
            useCase.execute(aCommand);
        });

        // then
        Assertions.assertEquals(expectedErrorCount, actualException.getErrors().size());
        Assertions.assertEquals(expectedErrorMessageOne, actualException.getErrors().get(0).message());
        Assertions.assertEquals(expectedErrorMessageTwo, actualException.getErrors().get(1).message());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));

        Mockito.verify(worshipDepartmentGateway, times(1)).existsByIds(eq(worshipDepartmentsWithInvalidIds));

        Mockito.verify(memberGateway, times(0)).update(any());
    }

    private List<String> asString(final List<WorshipDepartmentID> ids) {
        return ids.stream()
                .map(WorshipDepartmentID::getValue)
                .toList();
    }
}
