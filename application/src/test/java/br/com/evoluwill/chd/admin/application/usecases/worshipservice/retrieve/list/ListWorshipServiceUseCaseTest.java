package br.com.evoluwill.chd.admin.application.usecases.worshipservice.retrieve.list;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.WorshipServiceOutput;
import br.com.evoluwill.chd.admin.domain.fixture.PaginationFixture;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;

class ListWorshipServiceUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultListWorshipServiceUseCase useCase;

    @Mock
    private WorshipServiceGateway worshipServiceGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(worshipServiceGateway);
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship service, should return worship services")
    void testGivenAValidQueryWhenCallsListWorshipServiceShouldReturnWorshipServices() {
        final var worshipServices = List.of(
                WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true),
                WorshipService.newWorshipService(WorshipServiceFixture.ALT_DESCRIPTION, true));

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "";
        final var expectedSort = "description";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 2;

        final var expectedItems = worshipServices.stream()
                .map(WorshipServiceOutput::from)
                .toList();

        final var expectedPagination = new Pagination<>(
                expectedPage,
                expectedPerPage,
                expectedTotal,
                worshipServices);

        when(worshipServiceGateway.findAll(any()))
                .thenReturn(expectedPagination);

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(expectedPage, actualOutput.currentPage());
        Assertions.assertEquals(expectedPerPage, actualOutput.perPage());
        Assertions.assertEquals(expectedTotal, actualOutput.total());
        Assertions.assertEquals(expectedItems, actualOutput.items());

        Mockito.verify(worshipServiceGateway, times(1)).findAll(eq(aQuery));
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship service and result is empty, should return empty page")
    void testGivenAValidQueryWhenCallsListWorshipServiceAndResultIsEmptyShouldReturnEmptyPage() {
        final var worshipServices = List.<WorshipService>of();

        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "";
        final var expectedSort = "description";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedTotal = 0;
        final var expectedItems = List.<WorshipServiceOutput>of();

        final var expectedPagination = new Pagination<>(
                expectedPage,
                expectedPerPage,
                expectedTotal,
                worshipServices);

        when(worshipServiceGateway.findAll(any()))
                .thenReturn(expectedPagination);

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualOutput = useCase.execute(aQuery);

        Assertions.assertEquals(expectedPage, actualOutput.currentPage());
        Assertions.assertEquals(expectedPerPage, actualOutput.perPage());
        Assertions.assertEquals(expectedTotal, actualOutput.total());
        Assertions.assertEquals(expectedItems, actualOutput.items());

        Mockito.verify(worshipServiceGateway, times(1)).findAll(eq(aQuery));
    }

    @Test
    @DisplayName("Given a valid query, when calls list worship service and gateway throws random error, should return exception")
    void testGivenAValidQueryWhenCallsListWorshipServiceAndGatewayThrowsRandomErrorShouldReturnException() {
        final var expectedPage = PaginationFixture.DEFAULT_PAGE;
        final var expectedPerPage = PaginationFixture.DEFAULT_PER_PAGE;
        final var expectedTerms = "";
        final var expectedSort = "description";
        final var expectedDirection = PaginationFixture.DIRECTION_ASC;
        final var expectedErrorMessage = TestMessagesFixture.GATEWAY_ERROR;

        when(worshipServiceGateway.findAll(any()))
                .thenThrow(new IllegalStateException(expectedErrorMessage));

        final var aQuery = new SearchQuery(expectedPage, expectedPerPage, expectedTerms, expectedSort,
                expectedDirection);

        final var actualOutput = Assertions.assertThrows(
                IllegalStateException.class,
                () -> useCase.execute(aQuery));

        Assertions.assertEquals(expectedErrorMessage, actualOutput.getMessage());

        Mockito.verify(worshipServiceGateway, times(1)).findAll(eq(aQuery));
    }
}
