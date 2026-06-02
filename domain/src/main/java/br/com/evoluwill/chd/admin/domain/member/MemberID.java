package br.com.evoluwill.chd.admin.domain.member;

import java.util.Objects;

import br.com.evoluwill.chd.admin.domain.Identifier;
import br.com.evoluwill.chd.admin.domain.utils.IdUtils;

public class MemberID extends Identifier {

    private final String value;

    private MemberID(final String value) {
        Objects.requireNonNull(value);
        this.value = value;
    }

    public static MemberID unique() {
        return MemberID.from(IdUtils.uuid());
    }

    public static MemberID from(final String anId) {
        return new MemberID(anId);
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
        final MemberID that = (MemberID) o;
        return getValue().equals(that.getValue());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getValue());
    }
}
