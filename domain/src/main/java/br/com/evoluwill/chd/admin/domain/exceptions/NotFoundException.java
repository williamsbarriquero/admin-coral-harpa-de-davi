package br.com.evoluwill.chd.admin.domain.exceptions;

import java.io.Serial;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import br.com.evoluwill.chd.admin.domain.AggregateRoot;
import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.validation.Error;

public class NotFoundException extends DomainException {

    @Serial
    private static final long serialVersionUID = -6314296608568347729L;

    protected NotFoundException(final String aMessage, final List<Error> anErrors) {
        super(aMessage, anErrors);
    }

    public static NotFoundException with(final Class<? extends AggregateRoot<?>> anAggregate, final Identifier id) {
        final var anError = "%s with ID %s was not found".formatted(anAggregate.getSimpleName(), id.getValue());

        return new NotFoundException(anError, Collections.emptyList());
    }

    public static Supplier<NotFoundException> supplier(
            final Class<? extends AggregateRoot<?>> aggregate, final Identifier id) {
        return () -> with(aggregate, id);
    }

    public static NotFoundException with(final Error error) {
        return new NotFoundException(error.message(), List.of(error));
    }
}
