package com.libera.app.invoice;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByIdAndCustomerCompanyId(Long invoiceId, Long companyId);

    List<Invoice> findAllByInvoiceTypeAndCustomerCompanyId(InvoiceType invoiceType, Long companyId);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceType = :invoiceType AND i.customerCompany.id = :companyId AND (i.invoiceNumber LIKE :search OR i.customer.name LIKE :search)")
    List<Invoice> findAllByInvoiceTypeAndCustomerCompanyIdAndSearching(@Param("invoiceType") InvoiceType invoiceType,
            @Param("companyId") Long companyId, @Param("search") String search);

    @Query("SELECT SUM(i.totalAmount) FROM Invoice i WHERE (i.invoiceType = 'RECIBO' OR i.invoiceType = 'FATURA_RECIBO') AND i.customerCompany.id = :companyId")
    BigDecimal getTotalInvoicesByType(@Param("companyId") Long companyId);

    @Query("SELECT SUM(i.taxAmount) FROM Invoice i WHERE (i.invoiceType = 'RECIBO' OR i.invoiceType = 'FATURA_RECIBO') AND i.customerCompany.id = :companyId")
    BigDecimal getTotalTaxesToPay(@Param("companyId") Long companyId);
}
