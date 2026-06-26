package br.com.evoluwill.chd.admin.application.member.retrieve.list;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list.ListMemberUseCase;
import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberJpaEntity;
import br.com.evoluwill.chd.admin.infrastructure.member.persistence.MemberRepository;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;

@IntegrationTest
class ListMemberUseCaseIT {

    @MockitoSpyBean
    private ListMemberUseCase useCase;

    @MockitoSpyBean
    private MemberRepository memberRepository;

    @Test
    @DisplayName("Given a valid query, when calls list member, should return members")
    void testGivenAValidQueryWhenCallsListMemberShouldReturnMembers() {
        // given
        final var members = List.of(
                MemberFixture.newDefaultMember(),
                Member.newMember(MemberFixture.ALT_NAME, MemberFixture.ALT_PHONE, MemberFixture.ALT_BIRTH_DATE, true, MemberType.LEADER));

        memberRepository.saveAllAndFlush(
                members.stream()
                        .map(MemberJpaEntity::from)
                        .toList());

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "J";
        final var expectedSort = "createdAt";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 2;

        final var expectedItems = members.stream()
                .map(MemberOutput::from)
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
    @DisplayName("Given a valid query, when calls list member and result is empty, should return members")
    void testGivenAValidQueryWhenCallsListMemberAndResultIsEmptyShouldReturnMembers() {
        // given
        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "A";
        final var expectedSort = "createdAt";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 0;

        final var expectedItems = List.<MemberOutput>of();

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
