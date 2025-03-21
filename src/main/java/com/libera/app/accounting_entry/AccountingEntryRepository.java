package com.libera.app.accounting_entry;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountingEntryRepository extends JpaRepository<AccountingEntry, Long> {

    List<AccountingEntry> findByCustomerCompanyId(Long customerCompanyId);

    List<AccountingEntry> findByCustomerCompanyIdAndType(Long customerCompanyId, MovimentType type);

    @Query("""
            SELECT ae FROM AccountingEntry ae
            WHERE DATE(ae.dataCriacao) BETWEEN :start AND :end AND ae.customerCompany.id = :customerCompanyId
            """)
    List<AccountingEntry> findAllByDateInterval(@Param("start") LocalDate start, @Param("end") LocalDate end, @Param("customerCompanyId") Long customerCompanyId);

}
