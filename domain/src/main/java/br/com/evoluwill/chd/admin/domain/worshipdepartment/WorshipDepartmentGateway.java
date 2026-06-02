package br.com.evoluwill.chd.admin.domain.worshipdepartment;

import java.util.List;
import java.util.Optional;

public interface WorshipDepartmentGateway {
    WorshipDepartment create(WorshipDepartment worshipDepartment);

    WorshipDepartment update(WorshipDepartment worshipDepartment);

    void deleteById(WorshipDepartmentID worshipDepartmentId);

    List<WorshipDepartment> findAll();

    Optional<WorshipDepartment> findById(WorshipDepartmentID worshipDepartmentId);

    Optional<WorshipDepartment> findByName(String name);

    List<WorshipDepartmentID> existsByIds(Iterable<WorshipDepartmentID> worshipDepartmentIds);
}