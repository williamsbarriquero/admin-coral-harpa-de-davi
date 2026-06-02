package br.com.evoluwill.chd.admin.application.member.retrieve.list;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.ListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.MemberListOutput;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;

@IntegrationTest
class ListMemberUseCaseIT {

    @MockitoSpyBean
    private ListMemberUseCase useCase;

    @MockitoSpyBean
    private MemberRepository memberRepository;

    @Test
    void givenAValidQuery_whenCallsListMember_shouldReturnMembers() {
        // given
        final var members = List.of(
                Member.newMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true, MemberType.COMPONENT),
                Member.newMember("Jane Doe", "11888888888", LocalDate.of(1985, 5, 20), true, MemberType.LEADER));

        memberRepository.saveAllAndFlush(
                members.stream()
                        .map(MemberJpaEntity::from)
                        .toList());

        final var expectedPage = 0;
        final var expectedPerPage = 10;
        final var expectedTerms = "J";
        final var expectedSort = "createdAt";
        final var expectedDirection = "asc";
        final var expectedTotal = 2;

        final var expectedItems = members.stream()
                .map(MemberListOutput::from)
                .toList();

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        // when
        final var actualOutput = useCase.execute(aQuery);

        // then
        Assertions.assertEquals(expectedPage, actualOutput.currentPage());
        Assertions.assertEquals(expectedPerPage, actualOutput.perPage());
        Assertions.assertEquals(expectedTotal, actualOutput.total());
        Assertions.assertTrue(
                expectedItems.size() == actualOutput.items().size()
                        && expectedItems.containsAll(actualOutput.items()));
    }

    @Test
    void givenAValidQuery_whenCallsListMemberAndResultIsEmpty_shouldReturnMembers() {
        // given
        final var expectedPage = 0;
        final var expectedPerPage = 10;
        final var expectedTerms = "A";
        final var expectedSort = "createdAt";
        final var expectedDirection = "asc";
        final var expectedTotal = 0;

        final var expectedItems = List.<MemberListOutput>of();

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        // when
        final var actualOutput = useCase.execute(aQuery);

        // then
        Assertions.assertEquals(expectedPage, actualOutput.currentPage());
        Assertions.assertEquals(expectedPerPage, actualOutput.perPage());
        Assertions.assertEquals(expectedTotal, actualOutput.total());
        Assertions.assertEquals(expectedItems, actualOutput.items());
    }
}
