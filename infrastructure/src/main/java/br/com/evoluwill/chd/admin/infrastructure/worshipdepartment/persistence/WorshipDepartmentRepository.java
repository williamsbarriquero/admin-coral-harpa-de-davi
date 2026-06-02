package br.com.evoluwill.chd.admin.infrastructure.worshipdepartment.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorshipDepartmentRepository extends JpaRepository<WorshipDepartmentJpaEntity, String> {

    Optional<WorshipDepartmentJpaEntity> findByName(String name);

    @Query(value = "select w.id from WorshipDepartment w where w.id in :ids")
    List<String> existsByIds(@Param("ids") List<String> ids);
}
