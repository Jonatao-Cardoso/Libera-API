package com.libera.app.service;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRepository extends JpaRepository<SService, Long> {

    List<SService> findByDepartmentId(Long departmentId);
    List<SService> findByNameContainingIgnoreCaseOrAcronymContainingIgnoreCase(String name, String acronym);
}
