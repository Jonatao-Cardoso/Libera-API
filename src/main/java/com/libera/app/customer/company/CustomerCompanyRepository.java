package com.libera.app.customer.company;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerCompanyRepository extends JpaRepository<CustomerCompany, Long> {

    @Query("SELECT c FROM CustomerCompany c WHERE c.companyName LIKE :name")
    List<CustomerCompany> findByCompanyName(@Param("name") String name);
    
    boolean existsByCompanyNif(String companyNif);
}
