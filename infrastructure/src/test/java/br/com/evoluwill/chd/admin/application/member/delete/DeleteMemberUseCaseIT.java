package br.com.evoluwill.chd.admin.application.member.delete;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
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

@IntegrationTest
class DeleteMemberUseCaseIT {

    @MockitoSpyBean
    private DeleteMemberUseCase useCase;

    @MockitoSpyBean
    private MemberGateway memberGateway;

    @MockitoSpyBean
    private MemberRepository memberRepository;

    @Test
    void givenAValidMemberId_whenCallsDeleteMember_shouldDeleteMember() {
        final var aMember = memberGateway.create(
                Member.newMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT));

        final var expectedId = aMember.getId();

        Assertions.assertEquals(1, memberRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(0, memberRepository.count());
        Assertions.assertFalse(memberRepository.existsById(expectedId.getValue()));
    }

    @Test
    void givenAnInvalidMemberId_whenCallsDeleteMember_shouldBeOk() {
        memberGateway.create(
                Member.newMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT));

        final var expectedId = MemberID.from("123");

        Assertions.assertEquals(1, memberRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(1, memberRepository.count());
    }
}
