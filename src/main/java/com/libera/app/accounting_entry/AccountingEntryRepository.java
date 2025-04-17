package com.libera.app.accounting_entry;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;
import com.libera.app.customer.company.CustomerCompany;

public interface AccountingEntryRepository extends JpaRepository<AccountingEntry, Long> {

        List<AccountingEntry> findByCustomerCompanyId(Long customerCompanyId);

        List<AccountingEntry> findByCustomerCompanyIdAndType(Long customerCompanyId, MovimentType type);

        @Query("""
                        SELECT ae FROM AccountingEntry ae
                        WHERE DATE(ae.dataCriacao) BETWEEN :start AND :end AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByDateInterval(@Param("start") LocalDate start, @Param("end") LocalDate end,
                        @Param("customerCompanyId") Long customerCompanyId);

        @Query("""
                        SELECT ae FROM AccountingEntry ae
                        WHERE DATE(ae.dataCriacao) BETWEEN :start AND :end AND ae.type = :type AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByTypeAndDateInterval(@Param("type") MovimentType type,
                        @Param("start") LocalDate start, @Param("end") LocalDate end,
                        @Param("customerCompanyId") Long customerCompanyId);

        Optional<AccountingEntry> findByIdAndCustomerCompanyId(Long entryId, Long companyId);

        @Query("""
                        SELECT ae FROM AccountingEntry ae
                        WHERE ae.type = :type AND ae.accountPayable.status = :status AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByTypeAndStatus(@Param("type") MovimentType type,
                        @Param("status") AccountPayableStatus status,
                        @Param("customerCompanyId") Long customerCompanyId);

}
