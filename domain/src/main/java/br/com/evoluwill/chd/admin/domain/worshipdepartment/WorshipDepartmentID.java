package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.utils.IdUtils;

public class WorshipDepartmentID extends Identifier {

    private final String value;

    private WorshipDepartmentID(final String value) {
        Objects.requireNonNull(value);
        this.value = value;
    }

    public static WorshipDepartmentID unique() {
        return WorshipDepartmentID.from(IdUtils.uuid());
    }

    public static WorshipDepartmentID from(final String anId) {
        return new WorshipDepartmentID(anId);
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final WorshipDepartmentID that = (WorshipDepartmentID) o;
        return getValue().equals(that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue());
    }
}
