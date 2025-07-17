package com.libera.app.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libera.app.saft.PaymentsTotals;
import com.libera.app.saft.SalesInvoiceTotals;
import com.libera.app.saft.WorkingDocsTotals;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
        Optional<Invoice> findByIdAndCustomerCompanyId(Long invoiceId, Long companyId);

        List<Invoice> findAllByInvoiceTypeAndCustomerCompanyId(InvoiceType invoiceType, Long companyId);

        @Query("SELECT i FROM Invoice i WHERE i.invoiceType = :invoiceType AND i.customerCompany.id = :companyId AND (i.invoiceNumber LIKE :search OR i.customer.name LIKE :search)")
        List<Invoice> findAllByInvoiceTypeAndCustomerCompanyIdAndSearching(
                        @Param("invoiceType") InvoiceType invoiceType,
                        @Param("companyId") Long companyId, @Param("search") String search);

        @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE (i.invoiceType = 'RECIBO' OR i.invoiceType = 'FATURA_RECIBO') AND i.customerCompany.id = :companyId")
        BigDecimal getTotalInvoicesByType(@Param("companyId") Long companyId);

        @Query("SELECT SUM(i.taxAmount) FROM Invoice i WHERE (i.invoiceType = 'RECIBO' OR i.invoiceType = 'FATURA_RECIBO') AND i.customerCompany.id = :companyId")
        BigDecimal getTotalTaxesToPay(@Param("companyId") Long companyId);

        @Query("""
                        SELECT i.hashMsg
                        FROM Invoice i
                        WHERE i.invoiceType = :invoiceType
                          AND i.customerCompany.id = :companyId
                          AND i.id = (SELECT MAX(sub.id)
                                                  FROM Invoice sub
                                                  WHERE sub.invoiceType = :invoiceType
                                                        AND sub.customerCompany.id = :companyId)
                        """)
        Optional<String> findLastInvoiceHashByTypeAndCompanyId(@Param("invoiceType") InvoiceType invoiceType,
                        @Param("companyId") Long companyId);

        @Query("SELECT i FROM Invoice i WHERE i.invoiceType IN ('FATURA', 'FATURA_RECIBO', 'NOTA_CREDITO') AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        List<Invoice> findAllSalesInvoicesByTypeAndCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        @Query("SELECT i FROM Invoice i WHERE i.invoiceType = 'PROFORMA' AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        List<Invoice> findAllWorkingDocsByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        @Query("SELECT i FROM Invoice i WHERE i.invoiceType = 'RECIBO' AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        List<Invoice> findAllPaymentsByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        @Query("SELECT COUNT(i) FROM Invoice i WHERE i.invoiceType IN ('FATURA', 'FATURA_RECIBO', 'NOTA_CREDITO') AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        Long countSalesInvoicesByTypeAndCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        @Query("SELECT COUNT(i) FROM Invoice i WHERE i.invoiceType = 'PROFORMA' AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        Long countWorkinDocsByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        @Query("SELECT COUNT(i) FROM Invoice i WHERE i.invoiceType = 'RECIBO' AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        Long countPaymentsByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

        @Query("""
                        SELECT new com.libera.app.saft.SalesInvoiceTotals(
                        SUM(CASE WHEN i.invoiceType IN ('FATURA', 'FATURA_RECIBO') AND i.invoiceStatus != 'ANULLED' THEN i.total ELSE 0 END) AS totalCredit,
                        SUM(CASE WHEN i.invoiceType = 'NOTA_CREDITO' THEN i.total ELSE 0 END) AS totalDebit)
                        FROM Invoice i WHERE i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate
                                """)
        SalesInvoiceTotals getSalesInvoicesTotalDebitAndCreditByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        @Query("""
                        SELECT new com.libera.app.saft.WorkingDocsTotals(SUM(CASE WHEN i.invoiceType = 'PROFORMA' THEN i.total ELSE 0 END) AS totalCredit)
                        FROM Invoice i WHERE i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate
                                """)
        WorkingDocsTotals getWorkingDocsTotalCreditByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        @Query("""
                        SELECT new com.libera.app.saft.PaymentsTotals(SUM(CASE WHEN i.invoiceType = 'RECIBO' THEN i.totalAmount ELSE 0 END) AS totalCredit)
                        FROM Invoice i WHERE i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate
                                """)
        PaymentsTotals getPaymentsTotalCreditByCompanyIdAndPeriod(@Param("companyId") Long companyId,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);

        @Query("SELECT i FROM Invoice i WHERE i.invoiceType = :invoiceType AND i.customerCompany.id = :companyId AND DATE(i.invoiceDate) BETWEEN :startDate AND :endDate")
        List<Invoice> findAllByInvoiceTypeAndCustomerCompanyIdAndDateInterval(@Param("invoiceType") InvoiceType invoiceType,
                @Param("companyId") Long companyId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
