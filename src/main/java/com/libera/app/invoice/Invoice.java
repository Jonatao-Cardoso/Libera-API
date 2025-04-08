package com.libera.app.invoice;

import java.math.BigDecimal;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "invoices")
public class Invoice extends BaseEntity {

    private String invoiceNumber;
    private String customerName;
    private String customerAddress;
    private String customerEmail;
    private String invoiceDate;
    private String dueDate;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    private CustomerCompany customerCompany;

}
