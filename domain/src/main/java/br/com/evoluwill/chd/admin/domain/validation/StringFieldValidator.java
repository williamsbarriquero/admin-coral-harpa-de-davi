package br.com.evoluwill.chd.admin.domain.validation;

public final class StringFieldValidator {

    private StringFieldValidator() {
    }

    public static boolean validateNotNullOrEmpty(
            final ValidationHandler handler, final String fieldName, final String value) {
        if (value == null) {
            handler.append(new Error("'%s' should not be null".formatted(fieldName)));
            return false;
        }

        if (value.isBlank()) {
            handler.append(new Error("'%s' should not be empty".formatted(fieldName)));
            return false;
        }

        return true;
    }

    public static boolean validateTrimmedLengthBetween(
            final ValidationHandler handler,
            final String fieldName,
            final String value,
            final int minLength,
            final int maxLength) {
        final int length = value.trim().length();
        if (length < minLength || length > maxLength) {
            handler.append(new Error(
                    "'%s' must be between %d and %d characters".formatted(fieldName, minLength, maxLength)));
            return false;
        }

        return true;
    }
}
