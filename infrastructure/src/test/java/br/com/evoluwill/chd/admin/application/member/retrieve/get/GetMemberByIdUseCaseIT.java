package br.com.evoluwill.chd.admin.application.member.retrieve.get;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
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

@IntegrationTest
class GetMemberByIdUseCaseIT {

    @MockitoSpyBean
    private GetMemberByIdUseCase useCase;

    @MockitoSpyBean
    private MemberGateway memberGateway;

    @MockitoSpyBean
    private WorshipDepartmentGateway worshipDepartmentGateway;

    @Test
    void givenAValidId_whenCallsGetMember_shouldReturnMember() {
        // given
        final var coral = worshipDepartmentGateway.create(WorshipDepartment.newWorshipDepartment("Coral", true));

        final var jovens = worshipDepartmentGateway
                .create(WorshipDepartment.newWorshipDepartment("Jovens", true));

        final var expectedName = "John Doe";
        final var expectedPhone = "11999999999";
        final var expectedBirthDate = LocalDate.of(1990, 1, 1);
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
    void givenAValidId_whenCallsGetMemberAndDoesNotExists_shouldReturnNotFound() {
        // given
        final var expectedErrorMessage = "Member with ID 123 was not found";

        final var expectedId = MemberID.from("123");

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
