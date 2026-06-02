package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import br.com.evoluwill.chd.admin.domain.validation.Error;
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
        String name = this.worshipDepartment.getName();
        if (name == null) {
            this.validationHandler().append(new Error("'name' should not be null"));
            return;
        }

        if (name.isBlank()) {
            this.validationHandler().append(new Error("'name' should not be empty"));
            return;
        }

        final int length = name.trim().length();
        if (length > NAME_MAX_LENGTH || length < NAME_MIN_LENGTH) {
            this.validationHandler().append(new Error("'name' must be between 3 and 50 characters"));
        }
    }
}
