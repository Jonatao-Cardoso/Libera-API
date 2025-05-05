package com.libera.app.saft;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SaftRepository extends JpaRepository<Saft, Long> {

    List<Saft> getAllByCustomerCompanyId(Long id);

}
