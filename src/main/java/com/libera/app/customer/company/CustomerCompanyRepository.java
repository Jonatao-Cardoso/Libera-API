package com.libera.app.customer.company;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerCompanyRepository extends JpaRepository<CustomerCompany, Long> {
    List<CustomerCompany> findByCompanyNameContainingIgnoreCase(String name);
    boolean existsByCompanyNif(String companyNif);
}
