package br.com.evoluwill.chd.admin.domain.fixture;

import br.com.evoluwill.chd.admin.domain.AggregateRoot;
import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.member.Member;
import br.com.evoluwill.chd.admin.domain.worshipdepartment.WorshipDepartment;
import br.com.evoluwill.chd.admin.domain.worshipservice.WorshipService;

public final class TestMessagesFixture {

    public static final String NOTIFICATION_ERROR = "Error";
    public static final String GATEWAY_ERROR = "Gateway error";

    private TestMessagesFixture() {
    }

    public static String notFoundMessage(final Class<? extends AggregateRoot<?>> aggregate, final Identifier id) {
        return notFoundMessage(aggregate, id.getValue());
    }

    public static String notFoundMessage(final Class<? extends AggregateRoot<?>> aggregate, final String id) {
        return "%s with ID %s was not found".formatted(aggregate.getSimpleName(), id);
    }

    public static String memberNotFoundMessage() {
        return notFoundMessage(Member.class, TestIdsFixture.FIXED_ID);
    }

    public static String memberNotFoundMessage(final String id) {
        return notFoundMessage(Member.class, id);
    }

    public static String worshipDepartmentNotFoundMessage() {
        return notFoundMessage(WorshipDepartment.class, TestIdsFixture.FIXED_ID);
    }

    public static String worshipDepartmentNotFoundMessage(final String id) {
        return notFoundMessage(WorshipDepartment.class, id);
    }

    public static String worshipServiceNotFoundMessage() {
        return notFoundMessage(WorshipService.class, TestIdsFixture.FIXED_ID);
    }

    public static String worshipServiceNotFoundMessage(final String id) {
        return notFoundMessage(WorshipService.class, id);
    }
}
