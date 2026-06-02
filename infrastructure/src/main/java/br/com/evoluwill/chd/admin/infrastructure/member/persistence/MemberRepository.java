package br.com.evoluwill.chd.admin.infrastructure.member.persistence;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MemberRepository extends JpaRepository<MemberJpaEntity, String> {

    Page<MemberJpaEntity> findAll(Specification<MemberJpaEntity> whereClause, Pageable page);

    @Query(value = "select m.id from Member m where m.id in :ids")
    List<String> existsByIds(@Param("ids") List<String> ids);
}
