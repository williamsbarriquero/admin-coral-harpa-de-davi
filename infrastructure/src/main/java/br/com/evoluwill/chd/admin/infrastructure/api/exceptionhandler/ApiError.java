package br.com.evoluwill.chd.admin.infrastructure.api.exceptionhandler;

import java.util.List;

import br.com.evoluwill.chd.admin.domain.exceptions.DomainException;
import br.com.evoluwill.chd.admin.domain.validation.Error;

public record ApiError(String message, List<Error> errors) {

    public static ApiError from(final DomainException ex) {
        return new ApiError(ex.getMessage(), ex.getErrors());
    }
}
