package br.com.evoluwill.chd.admin.application.member.delete;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.member.delete.DeleteMemberUseCase;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;

@IntegrationTest
class DeleteMemberUseCaseIT {

    @MockitoSpyBean
    private DeleteMemberUseCase useCase;

    @MockitoSpyBean
    private MemberGateway memberGateway;

    @MockitoSpyBean
    private MemberRepository memberRepository;

    @Test
    @DisplayName("Given a valid member id, when calls delete member, should delete member")
    void testGivenAValidMemberIdWhenCallsDeleteMemberShouldDeleteMember() {
        final var aMember = memberGateway.create(
                MemberFixture.newDefaultMember());

        final var expectedId = aMember.getId();

        Assertions.assertEquals(1, memberRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(0, memberRepository.count());
        Assertions.assertFalse(memberRepository.existsById(expectedId.getValue()));
    }

    @Test
    @DisplayName("Given an invalid member id, when calls delete member, should be ok")
    void testGivenAnInvalidMemberIdWhenCallsDeleteMemberShouldBeOk() {
        memberGateway.create(
                MemberFixture.newDefaultMember());

        final var expectedId = TestIdsFixture.memberId();

        Assertions.assertEquals(1, memberRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(1, memberRepository.count());
    }
}
