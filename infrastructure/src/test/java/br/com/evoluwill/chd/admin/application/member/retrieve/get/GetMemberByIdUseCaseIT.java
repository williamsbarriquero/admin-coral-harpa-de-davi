package br.com.evoluwill.chd.admin.application.member.retrieve.get;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get.GetMemberByIdUseCase;
import br.com.evoluwill.chd.admin.domain.exceptions.NotFoundException;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentGateway;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipDepartmentFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;

@IntegrationTest
class GetMemberByIdUseCaseIT {

    @MockitoSpyBean
    private GetMemberByIdUseCase useCase;

    @MockitoSpyBean
    private MemberGateway memberGateway;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Test
    @DisplayName("Given a valid id, when calls get member, should return member")
    void testGivenAValidIdWhenCallsGetMemberShouldReturnMember() {
        // given
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment(WorshipDepartmentFixture.NAME, true));

        final var jovens = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Jovens", true));

        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.COMPONENT;
        final var expectedWorshipDepartments = List.of(coral.getId(), jovens.getId());

        final var aMember = memberGateway.create(
                Member.newMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive, expectedMemberType)
                        .addWorshipDepartments(expectedWorshipDepartments));

        final var expectedId = aMember.getId();

        // when
        final var actualMember = useCase.execute(expectedId.getValue());

        // then
        Assertions.assertEquals(expectedId.getValue(), actualMember.id());
        Assertions.assertEquals(expectedName, actualMember.name());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertTrue(
                expectedWorshipDepartments.size() == actualMember.worshipDepartments().size()
                        && asString(expectedWorshipDepartments).containsAll(actualMember.worshipDepartments()));
        Assertions.assertEquals(aMember.getCreatedAt(), actualMember.createdAt());
        Assertions.assertEquals(aMember.getUpdatedAt(), actualMember.updatedAt());
        Assertions.assertEquals(aMember.getDeletedAt(), actualMember.deletedAt());
    }

    @Test
    @DisplayName("Given a valid id, when calls get member and does not exists, should return not found")
    void testGivenAValidIdWhenCallsGetMemberAndDoesNotExistsShouldReturnNotFound() {
        // given
        final var expectedErrorMessage = TestMessagesFixture.memberNotFoundMessage();

        final var expectedId = TestIdsFixture.memberId();

        // when
        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        // then
        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }

    private List<String> asString(final List<WorshipDepartmentID> ids) {
        return ids.stream()
                .map(WorshipDepartmentID::getValue)
                .toList();
    }
}
