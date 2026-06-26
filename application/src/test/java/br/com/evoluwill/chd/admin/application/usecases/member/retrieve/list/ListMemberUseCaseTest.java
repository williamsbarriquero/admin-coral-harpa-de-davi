package br.com.evoluwill.chd.admin.application.usecases.member.retrieve.list;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.application.usecases.member.MemberOutput;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberType;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;

class ListMemberUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultListMemberUseCase useCase;

    @Mock
    private MemberGateway memberGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(memberGateway);
    }

    @Test
    @DisplayName("Given a valid query, when calls list member, should return members")
    void testGivenAValidQueryWhenCallsListMemberShouldReturnMembers() {
        final var members = List.of(
                MemberFixture.newDefaultMember(),
                Member.newMember(
                        MemberFixture.ALT_NAME,
                        MemberFixture.ALT_PHONE,
                        MemberFixture.ALT_BIRTH_DATE,
                        true,
                        MemberType.LEADER));

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = PaginationFixture.SEARCH_JO;
        final var expectedSort = "createdAt";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 2;

        final var expectedItems = members.stream()
                .map(MemberOutput::from)
                .toList();

        final var expectedPagination = new Pagination<>(
                expectedPage,
                expectedPerPage,
                expectedTotal,
                members);

        when(memberGateway.findAll(any()))
                .thenReturn(expectedPagination);

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(expectedPage, actualOutput.currentPage());
        Assertions.assertEquals(expectedPerPage, actualOutput.perPage());
        Assertions.assertEquals(expectedTotal, actualOutput.total());
        Assertions.assertEquals(expectedItems, actualOutput.items());

        Mockito.verify(memberGateway, times(1)).findAll(eq(aQuery));
    }

    @Test
    @DisplayName("Given a valid query, when calls list member and result is empty, should return members")
    void testGivenAValidQueryWhenCallsListMemberAndResultIsEmptyShouldReturnMembers() {
        final var members = List.<Member>of();

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = PaginationFixture.SEARCH_JO;
        final var expectedSort = "createdAt";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 0;
        final var expectedItems = List.<MemberOutput>of();

        final var expectedPagination = new Pagination<>(
                expectedPage,
                expectedPerPage,
                expectedTotal,
                members);

        when(memberGateway.findAll(any()))
                .thenReturn(expectedPagination);

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(expectedPage, actualOutput.currentPage());
        Assertions.assertEquals(expectedPerPage, actualOutput.perPage());
        Assertions.assertEquals(expectedTotal, actualOutput.total());
        Assertions.assertEquals(expectedItems, actualOutput.items());

        Mockito.verify(memberGateway, times(1)).findAll(eq(aQuery));
    }

    @Test
    @DisplayName("Given a valid query, when calls list member and gateway throws random error, should return exception")
    void testGivenAValidQueryWhenCallsListMemberAndGatewayThrowsRandomErrorShouldReturnException() {
        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = PaginationFixture.SEARCH_JO;
        final var expectedSort = "createdAt";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedErrorMessage = TestMessagesFixture.GATEWAY_ERROR;

        when(memberGateway.findAll(any()))
                .thenThrow(new IllegalStateException(expectedErrorMessage));

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualOutput = Assertions.assertThrows(
                IllegalStateException.class,
                () -> useCase.execute(aQuery));

        Assertions.assertEquals(expectedErrorMessage, actualOutput.getMessage());

        Mockito.verify(memberGateway, times(1)).findAll(eq(aQuery));
    }
}
