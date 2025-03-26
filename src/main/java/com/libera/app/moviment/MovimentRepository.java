package com.libera.app.moviment;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentRepository extends JpaRepository<Moviment, Long> {

    List<Moviment> findAllByCustomerCompanyId(Long companyId);

}
