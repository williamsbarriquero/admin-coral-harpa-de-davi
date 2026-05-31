package br.com.evoluwill.chd.domain.member;

import java.util.Optional;

import br.com.evoluwill.chd.domain.pagination.Pagination;
import br.com.evoluwill.chd.domain.pagination.SearchQuery;

public interface MemberGateway {
    Member create(Member member);

    Member update(Member member);

    void deleteById(MemberID memberId);

    Pagination<Member> findAll(SearchQuery query);

    Optional<Member> findById(MemberID memberId);

    Optional<Member> findByName(String name);

    boolean existsByIds(Iterable<MemberID> memberIds);
}
