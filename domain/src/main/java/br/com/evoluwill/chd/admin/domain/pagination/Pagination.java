package br.com.evoluwill.chd.admin.domain.pagination;

import java.util.List;
import java.util.function.Function;

public record Pagination<T>(int currentPage, int perPage, long total, List<T> items) {

    public Pagination {
        items = List.copyOf(items);
    }

    public List<T> items() {
        return items;
    }

    public <R> Pagination<R> map(final Function<T, R> mapper) {
        final List<R> newItems = this.items.stream().map(mapper).toList();

        return new Pagination<>(currentPage, perPage, total, newItems);
    }
}
