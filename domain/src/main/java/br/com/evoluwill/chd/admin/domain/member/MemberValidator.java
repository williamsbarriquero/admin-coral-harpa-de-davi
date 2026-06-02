package br.com.evoluwill.chd.admin.domain.member;

import java.time.LocalDate;

import br.com.evoluwill.chd.admin.domain.validation.Error;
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
        String name = this.member.getName();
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
            this.validationHandler().append(new Error("'name' must be between 3 and 255 characters"));
        }
    }

    private void checkPhoneConstraints() {
        String phone = this.member.getPhone();
        if (phone == null) {
            this.validationHandler().append(new Error("'phone' should not be null"));
            return;
        }

        if (phone.isBlank()) {
            this.validationHandler().append(new Error("'phone' should not be empty"));
        }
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
