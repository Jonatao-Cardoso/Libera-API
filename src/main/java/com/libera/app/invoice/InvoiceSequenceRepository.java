package com.libera.app.invoice;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.libera.app.customer.company.CustomerCompany;

import jakarta.persistence.LockModeType;

public interface InvoiceSequenceRepository extends JpaRepository<InvoiceSequence, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<InvoiceSequence> findByCustomerCompanyAndYearAndInvoiceType(CustomerCompany company, int year,
            InvoiceType invoiceType);
}
