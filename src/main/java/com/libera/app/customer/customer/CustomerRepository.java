package com.libera.app.customer.customer;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

        boolean existsByNif(String nif);

        @Query("""
                        SELECT c FROM Customer c
                        WHERE c.name LIKE :search OR c.nif LIKE :search AND c.customerCompany.id = :companyId
                        """)
        List<Customer> findAllCustomersBySearching(@Param("search") String search, @Param("companyId") Long companyId);

        @Query("""
                        SELECT c FROM Customer c
                        WHERE c.customerCompany.id = :companyId
                        """)
        List<Customer> findAllCustomersByCompany(@Param("companyId") Long companyId);
}
