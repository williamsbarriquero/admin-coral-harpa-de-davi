package br.com.evoluwill.chd.admin.domain.validation;

import java.util.List;

public interface ValidationHandler {

    ValidationHandler append(Error error);

    ValidationHandler append(ValidationHandler handler);

    <T> T validate(Validation<T> validation);

    List<Error> getErrors();

    default boolean hasError() {
        final var errors = getErrors();
        return errors != null && !errors.isEmpty();
    }

    default Error firstError() {
        final var errors = getErrors();
        if (errors == null || errors.isEmpty()) {
            return null;
        }
        return errors.get(0);
    }

    interface Validation<T> {

        T validate();
    }
}
