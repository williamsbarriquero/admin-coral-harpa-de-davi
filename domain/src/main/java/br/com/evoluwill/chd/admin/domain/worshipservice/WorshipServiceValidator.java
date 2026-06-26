package br.com.evoluwill.chd.admin.domain.worshipservice;

import br.com.evoluwill.chd.admin.domain.validation.StringFieldValidator;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.Validator;

public class WorshipServiceValidator extends Validator {

    private static final int DESCRIPTION_MAX_LENGTH = 50;
    private static final int DESCRIPTION_MIN_LENGTH = 3;

    private final WorshipService worshipService;

    protected WorshipServiceValidator(final WorshipService worshipService, final ValidationHandler handler) {
        super(handler);
        this.worshipService = worshipService;
    }

    @Override
    public void validate() {
        checkDescriptionConstraints();
    }

    private void checkDescriptionConstraints() {
        final var description = this.worshipService.getDescription();
        final var handler = this.validationHandler();

        if (StringFieldValidator.validateNotNullOrEmpty(handler, "description", description)) {
            StringFieldValidator.validateTrimmedLengthBetween(
                    handler, "description", description, DESCRIPTION_MIN_LENGTH, DESCRIPTION_MAX_LENGTH);
        }
    }
}
