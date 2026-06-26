package br.com.evoluwill.chd.admin.application.usecases.member.delete;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.fixture.TestIdsFixture;
import br.com.evoluwill.chd.admin.domain.fixture.MemberFixture;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.fixture.TestMessagesFixture;

class DeleteMemberUseCaseTest extends UseCaseTest {

    @InjectMocks
    private DefaultDeleteMemberUseCase useCase;

    @Mock
    private MemberGateway memberGateway;

    @Override
    protected List<Object> getMocks() {
        return List.of(memberGateway);
    }

    @Test
    @DisplayName("Given a valid member id, when calls delete member, should delete member")
    void testGivenAValidMemberIdWhenCallsDeleteMemberShouldDeleteMember() {
        final var aMember = MemberFixture.newDefaultMember();
        final var expectedId = aMember.getId();

        doNothing()
                .when(memberGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(memberGateway, times(1)).deleteById(expectedId);
    }

    @Test
    @DisplayName("Given an invalid member id, when calls delete member, should be ok")
    void testGivenAnInvalidMemberIdWhenCallsDeleteMemberShouldBeOk() {
        final var expectedId = TestIdsFixture.memberId();

        doNothing()
                .when(memberGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(memberGateway, times(1)).deleteById(expectedId);
    }

    @Test
    @DisplayName("Given a valid member id, when calls delete member and gateway throws unexpected error, should receive exception")
    void testGivenAValidMemberIdWhenCallsDeleteMemberAndGatewayThrowsUnexpectedErrorShouldReceiveException() {
        final var aMember = MemberFixture.newDefaultMember();
        final var expectedId = aMember.getId();
        final var expectedErrorMessage = TestMessagesFixture.GATEWAY_ERROR;

        doThrow(new IllegalStateException(expectedErrorMessage))
                .when(memberGateway).deleteById(any());

        final var actualException = Assertions.assertThrows(IllegalStateException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
        Mockito.verify(memberGateway, times(1)).deleteById(expectedId);
    }
}
