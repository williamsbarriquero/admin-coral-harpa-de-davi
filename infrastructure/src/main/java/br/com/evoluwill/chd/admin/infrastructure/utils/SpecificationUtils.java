package br.com.evoluwill.chd.admin.infrastructure.utils;

import org.springframework.data.jpa.domain.Specification;

public final class SpecificationUtils {

    private SpecificationUtils() {
    }

    public static <T> Specification<T> like(final String prop, final String term) {
        return (root, query, cb) -> cb.like(cb.upper(root.get(prop)), SqlUtils.like(term.toUpperCase()));
    }

    public static <T> Specification<T> likeLocalDate(final String prop, final String term) {
        return (root, query, cb) -> cb.like(root.get(prop).as(String.class), SqlUtils.like(term));
    }
}
