package br.com.evoluwill.chd.admin.domain.fixture;

public final class ValidationFixture {

    public static final String NAME_NULL = "'name' should not be null";
    public static final String NAME_EMPTY = "'name' should not be empty";

    public static final String DESCRIPTION_NULL = "'description' should not be null";
    public static final String DESCRIPTION_EMPTY = "'description' should not be empty";
    public static final String DESCRIPTION_LENGTH = "'description' must be between 3 and 50 characters";

    private ValidationFixture() {
    }
}
