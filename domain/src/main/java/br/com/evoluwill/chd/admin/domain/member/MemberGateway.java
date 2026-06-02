package br.com.evoluwill.chd.admin.domain.member;

import java.util.List;
import java.util.Optional;

import br.com.evoluwill.chd.admin.domain.pagination.Pagination;
import br.com.evoluwill.chd.admin.domain.pagination.SearchQuery;

public interface MemberGateway {
    Member create(Member member);

    Member update(Member member);

    void deleteById(MemberID memberId);

    Pagination<Member> findAll(SearchQuery query);

    Optional<Member> findById(MemberID memberId);

    List<MemberID> existsByIds(Iterable<MemberID> memberIds);
}
