package br.com.evoluwill.chd.admin.domain.pagination;

public record SearchQuery(int page, int perPage, String terms, String sort, String direction) {

}
