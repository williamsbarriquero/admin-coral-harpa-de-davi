package br.com.evoluwill.chd.admin.domain.member;

import java.time.LocalDate;

import br.com.evoluwill.chd.admin.domain.validation.Error;
import br.com.evoluwill.chd.admin.domain.validation.StringFieldValidator;
import br.com.evoluwill.chd.admin.domain.validation.ValidationHandler;
import br.com.evoluwill.chd.admin.domain.validation.Validator;

public class MemberValidator extends Validator {

    private static final int NAME_MAX_LENGTH = 255;
    private static final int NAME_MIN_LENGTH = 3;

    private final Member member;

    protected MemberValidator(final Member member, final ValidationHandler handler) {
        super(handler);
        this.member = member;
    }

    @Override
    public void validate() {
        checkNameConstraints();
        checkPhoneConstraints();
        checkBirthDateConstraints();
    }

    private void checkNameConstraints() {
        final var name = this.member.getName();
        final var handler = this.validationHandler();

        if (StringFieldValidator.validateNotNullOrEmpty(handler, "name", name)) {
            StringFieldValidator.validateTrimmedLengthBetween(
                    handler, "name", name, NAME_MIN_LENGTH, NAME_MAX_LENGTH);
        }
    }

    private void checkPhoneConstraints() {
        StringFieldValidator.validateNotNullOrEmpty(this.validationHandler(), "phone", this.member.getPhone());
    }

    private void checkBirthDateConstraints() {
        LocalDate birthDate = this.member.getBirthDate();
        if (birthDate == null) {
            this.validationHandler().append(new Error("'birthDate' should not be null"));
            return;
        }

        if (birthDate.isAfter(LocalDate.now())) {
            this.validationHandler().append(new Error("'birthDate' should not be in the future"));
        }
    }
}
