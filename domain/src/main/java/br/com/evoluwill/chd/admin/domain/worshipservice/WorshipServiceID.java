package br.com.evoluwill.chd.admin.domain.worshipservice;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.utils.IdUtils;

public class WorshipServiceID extends Identifier {

    private final String value;

    private WorshipServiceID(final String value) {
        Objects.requireNonNull(value);
        this.value = value;
    }

    public static WorshipServiceID unique() {
        return WorshipServiceID.from(IdUtils.uuid());
    }

    public static WorshipServiceID from(final String anId) {
        return new WorshipServiceID(anId);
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
        final WorshipServiceID that = (WorshipServiceID) o;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
