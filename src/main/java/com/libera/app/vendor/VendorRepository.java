package com.libera.app.vendor;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
        boolean existsByNif(String nif);

        @Query("""
                        SELECT v FROM Vendor v
                        WHERE v.name LIKE :search OR v.nif LIKE :search AND v.customerCompany.id = :companyId
                        """)
        List<Vendor> findAllVendorsBySearching(@Param("search") String search, @Param("companyId") Long companyId);

        @Query("""
                        SELECT v FROM Vendor v
                        WHERE v.customerCompany.id = :companyId
                        """)
        List<Vendor> findAllVendorsByCompany(@Param("companyId") Long companyId);
}
