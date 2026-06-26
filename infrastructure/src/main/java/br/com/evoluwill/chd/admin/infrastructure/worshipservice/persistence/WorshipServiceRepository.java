package br.com.evoluwill.chd.admin.infrastructure.worshipservice.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorshipServiceRepository extends JpaRepository<WorshipServiceJpaEntity, String> {

    Page<WorshipServiceJpaEntity> findAll(Specification<WorshipServiceJpaEntity> spec, Pageable page);
}
