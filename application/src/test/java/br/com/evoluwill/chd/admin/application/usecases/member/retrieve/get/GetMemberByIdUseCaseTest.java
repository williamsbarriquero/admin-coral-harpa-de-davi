package br.com.evoluwill.chd.admin.application.usecases.member.retrieve.get;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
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
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartmentID;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;

class GetMemberByIdUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultGetMemberByIdUseCase useCase;

    @Mock
    private MemberGateway memberGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(memberGateway);
    }

    @Test
    @DisplayName("Given a valid id, when calls get member, should return member")
    void testGivenAValidIdWhenCallsGetMemberShouldReturnMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = true;
        final var expectedMemberType = MemberType.LEADER;
        final var expectedWorshipDepartments = List.of(
                TestIdsFixture.worshipDepartmentId(),
                TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID));

        final var aMember = Member.newMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType);
        aMember.addWorshipDepartment(TestIdsFixture.worshipDepartmentId());
        aMember.addWorshipDepartment(TestIdsFixture.worshipDepartmentId(TestIdsFixture.SECOND_ID));

        final var expectedId = aMember.getId();

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(aMember));

        final var actualMember = useCase.execute(expectedId.getValue());

        Assertions.assertEquals(expectedId.getValue(), actualMember.id());
        Assertions.assertEquals(expectedName, actualMember.name());
        Assertions.assertEquals(expectedPhone, actualMember.phone());
        Assertions.assertEquals(expectedBirthDate, actualMember.birthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.type());
        Assertions.assertEquals(asString(expectedWorshipDepartments), actualMember.worshipDepartments());
        Assertions.assertEquals(aMember.getCreatedAt(), actualMember.createdAt());
        Assertions.assertEquals(aMember.getUpdatedAt(), actualMember.updatedAt());
        Assertions.assertEquals(aMember.getDeletedAt(), actualMember.deletedAt());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
    }

    @Test
    @DisplayName("Given a valid id, when calls get inactive member, should return member")
    void testGivenAValidIdWhenCallsGetInactiveMemberShouldReturnMember() {
        final var expectedName = MemberFixture.NAME;
        final var expectedPhone = MemberFixture.PHONE;
        final var expectedBirthDate = MemberFixture.BIRTH_DATE;
        final var expectedIsActive = false;
        final var expectedMemberType = MemberType.COMPONENT;

        final var aMember = Member.newMember(expectedName, expectedPhone, expectedBirthDate, expectedIsActive,
                expectedMemberType);

        final var expectedId = aMember.getId();

        when(memberGateway.findById(any()))
                .thenReturn(Optional.of(aMember));

        final var actualMember = useCase.execute(expectedId.getValue());

        Assertions.assertEquals(expectedId.getValue(), actualMember.id());
        Assertions.assertEquals(expectedName, actualMember.name());
        Assertions.assertEquals(expectedPhone, actualMember.phone());
        Assertions.assertEquals(expectedBirthDate, actualMember.birthDate());
        Assertions.assertEquals(expectedIsActive, actualMember.isActive());
        Assertions.assertEquals(expectedMemberType, actualMember.type());
        Assertions.assertTrue(actualMember.worshipDepartments().isEmpty());
        Assertions.assertEquals(aMember.getCreatedAt(), actualMember.createdAt());
        Assertions.assertEquals(aMember.getUpdatedAt(), actualMember.updatedAt());
        Assertions.assertNotNull(actualMember.deletedAt());

        Mockito.verify(memberGateway, times(1)).findById(eq(expectedId));
    }

    @Test
    @DisplayName("Given a valid id, when calls get member and does not exists, should return not found")
    void testGivenAValidIdWhenCallsGetMemberAndDoesNotExistsShouldReturnNotFound() {
        final var expectedErrorMessage = TestMessagesFixture.memberNotFoundMessage();
        final var expectedId = TestIdsFixture.memberId();

        when(memberGateway.findById(eq(expectedId)))
                .thenReturn(Optional.empty());

        final var actualException = Assertions.assertThrows(NotFoundException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
    }
}
