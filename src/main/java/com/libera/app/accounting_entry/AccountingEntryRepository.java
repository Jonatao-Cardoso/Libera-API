package com.libera.app.accounting_entry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;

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
                        WHERE ae.transference.transferDate BETWEEN :start AND :end AND ae.type = :type AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByTransferAndDateInterval(@Param("type") MovimentType type,
                        @Param("start") LocalDate start, @Param("end") LocalDate end,
                        @Param("customerCompanyId") Long customerCompanyId);

        @Query("""
                        SELECT ae FROM AccountingEntry ae
                        WHERE ae.expense.date BETWEEN :start AND :end AND ae.type = :type AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByExpenseAndDateInterval(@Param("type") MovimentType type,
                        @Param("start") LocalDate start, @Param("end") LocalDate end,
                        @Param("customerCompanyId") Long customerCompanyId);
        
        @Query("""
                        SELECT ae FROM AccountingEntry ae
                        WHERE ae.revenue.date BETWEEN :start AND :end AND ae.type = :type AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByRevenueAndDateInterval(@Param("type") MovimentType type,
                        @Param("start") LocalDate start, @Param("end") LocalDate end,
                        @Param("customerCompanyId") Long customerCompanyId);

         @Query("""
                        SELECT ae FROM AccountingEntry ae
                        WHERE ae.accountPayable.issueDate BETWEEN :start AND :end AND ae.type = :type AND ae.customerCompany.id = :customerCompanyId
                        """)
        List<AccountingEntry> findAllByPayableAndDateInterval(@Param("type") MovimentType type,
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

        @Query("""
                        SELECT SUM(ae.value) FROM AccountingEntry ae
                        WHERE ae.type = 'REVENUE' AND ae.customerCompany.id = :companyId
                        """)
        BigDecimal getTotalReceita(@Param("companyId") Long companyId);

        @Query("""
                        SELECT SUM(ae.value) FROM AccountingEntry ae
                        WHERE ae.type = 'EXPENSE' AND ae.customerCompany.id = :companyId
                        """)
        BigDecimal getTotalDespesa(@Param("companyId") Long companyId);

        @Query("""
                            SELECT COALESCE(SUM(h.value), 0)
                            FROM AccountingEntry ae
                            JOIN ae.accountPayable ap
                            JOIN ap.history h
                            WHERE ae.customerCompany.id = :companyId
                              AND ae.type = 'ACCOUNT_PAYABLE'
                              AND h.status IN ('PARCELADO', 'PAGO')
                        """)
        BigDecimal sumPaidAndInstallmentByCompany(@Param("companyId") Long companyId);

        @Query("""
                SELECT SUM(ap.retentionValue) FROM AccountingEntry ae
                JOIN ae.accountPayable ap
                WHERE ae.customerCompany.id = :companyId
                AND ae.type = 'ACCOUNT_PAYABLE'
                        """)
        BigDecimal getTotalRetention(@Param("companyId") Long companyId);

}
