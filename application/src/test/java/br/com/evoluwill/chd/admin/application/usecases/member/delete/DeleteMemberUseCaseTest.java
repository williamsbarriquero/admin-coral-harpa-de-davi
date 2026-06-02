package br.com.evoluwill.chd.admin.application.usecases.member.delete;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import br.com.evoluwill.chd.admin.application.usecases.UseCaseTest;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.member.MemberGateway;
import br.com.evoluwill.chd.admin.domain.member.MemberID;
import br.com.evoluwill.chd.admin.domain.member.MemberType;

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
    void givenAValidMemberId_whenCallsDeleteMember_shouldDeleteMember() {
        final var aMember = Member.newMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true,
                MemberType.COMPONENT);
        final var expectedId = aMember.getId();

        doNothing()
                .when(memberGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(memberGateway, times(1)).deleteById(expectedId);
    }

    @Test
    void givenAnInvalidMemberId_whenCallsDeleteMember_shouldBeOk() {
        final var expectedId = MemberID.from("123");

        doNothing()
                .when(memberGateway).deleteById(any());

        Assertions.assertDoesNotThrow(() -> useCase.execute(expectedId.getValue()));

        Mockito.verify(memberGateway, times(1)).deleteById(expectedId);
    }

    @Test
    void givenAValidMemberId_whenCallsDeleteMemberAndGatewayThrowsUnexpectedError_shouldReceiveException() {
        final var aMember = Member.newMember("John Doe", "11999999999", LocalDate.of(1990, 1, 1), true,
                MemberType.COMPONENT);
        final var expectedId = aMember.getId();
        final var expectedErrorMessage = "Gateway error";

        doThrow(new IllegalStateException(expectedErrorMessage))
                .when(memberGateway).deleteById(any());

        final var actualException = Assertions.assertThrows(IllegalStateException.class, () -> {
            useCase.execute(expectedId.getValue());
        });

        Assertions.assertEquals(expectedErrorMessage, actualException.getMessage());
        Mockito.verify(memberGateway, times(1)).deleteById(expectedId);
    }
}
