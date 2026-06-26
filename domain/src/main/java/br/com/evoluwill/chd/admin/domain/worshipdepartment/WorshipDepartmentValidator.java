package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import br.com.evoluwill.chd.admin.domain.validation.StringFieldValidator;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.Validator;

public class WorshipDepartmentValidator extends Validator {

    private static final int NAME_MAX_LENGTH = 50;
    private static final int NAME_MIN_LENGTH = 3;

    private final WorshipDepartment worshipDepartment;

    protected WorshipDepartmentValidator(final WorshipDepartment worshipDepartment, final ValidationHandler handler) {
        super(handler);
        this.worshipDepartment = worshipDepartment;
    }

    @Override
    public void validate() {
        checkNameConstraints();
    }

    private void checkNameConstraints() {
        final var name = this.worshipDepartment.getName();
        final var handler = this.validationHandler();

        if (StringFieldValidator.validateNotNullOrEmpty(handler, "name", name)) {
            StringFieldValidator.validateTrimmedLengthBetween(
                    handler, "name", name, NAME_MIN_LENGTH, NAME_MAX_LENGTH);
        }
    }
}
