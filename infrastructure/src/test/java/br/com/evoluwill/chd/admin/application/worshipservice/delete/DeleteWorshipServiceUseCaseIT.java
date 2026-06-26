package br.com.evoluwill.chd.admin.application.worshipservice.delete;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import br.com.evoluwill.chd.admin.IntegrationTest;
import br.com.evoluwill.chd.admin.application.usecases.worshipservice.delete.DeleteWorshipServiceUseCase;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.WorshipServiceFixture;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipServiceGateway;
import br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence.WorshipServiceRepository;

@IntegrationTest
class DeleteWorshipServiceUseCaseIT {

    @MockitoSpyBean
    private DeleteWorshipServiceUseCase useCase;

    @MockitoSpyBean
    private WorshipServiceGateway worshipServiceGateway;

    @MockitoSpyBean
    private WorshipServiceRepository worshipServiceRepository;

    @Test
    @DisplayName("Given a valid active worship service id, when calls delete worship service, should soft delete it")
    void testGivenAValidActiveWorshipServiceIdWhenCallsDeleteWorshipServiceShouldSoftDeleteIt() {
        final var aWorshipService = worshipServiceGateway
                .create(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true));

        final var expectedId = aWorshipService.getId();

        Assertions.assertEquals(1, worshipServiceRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(1, worshipServiceRepository.count());

        final var actualEntity = worshipServiceRepository.findById(expectedId.getValue()).get();

        Assertions.assertFalse(actualEntity.isActive());
        Assertions.assertNotNull(actualEntity.getDeletedAt());
    }

    @Test
    @DisplayName("Given an invalid worship service id, when calls delete worship service, should be idempotent")
    void testGivenAnInvalidWorshipServiceIdWhenCallsDeleteWorshipServiceShouldBeIdempotent() {
        worshipServiceGateway.create(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, true));

        final var expectedId = TestIdsFixture.worshipServiceId();

        Assertions.assertEquals(1, worshipServiceRepository.count());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Assertions.assertEquals(1, worshipServiceRepository.count());
    }

    @Test
    @DisplayName("Given an already deleted worship service id, when calls delete worship service again, should keep deleted at")
    void testGivenAnAlreadyDeletedWorshipServiceIdWhenCallsDeleteWorshipServiceAgainShouldKeepDeletedAt() {
        final var aWorshipService = worshipServiceGateway
                .create(WorshipService.newWorshipService(WorshipServiceFixture.DESCRIPTION, false));

        final var expectedId = aWorshipService.getId();
        final var expectedDeletedAt = aWorshipService.getDeletedAt();

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        final var actualEntity = worshipServiceRepository.findById(expectedId.getValue()).get();

        Assertions.assertFalse(actualEntity.isActive());
        Assertions.assertEquals(expectedDeletedAt, actualEntity.getDeletedAt());
    }
}
