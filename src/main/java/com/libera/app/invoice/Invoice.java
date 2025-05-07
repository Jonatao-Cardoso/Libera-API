package com.libera.app.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.libera.app.bank.Bank;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.customer.customer.Customer;
import com.libera.app.invoice.lines.InvoiceLine;
import com.libera.app.invoice.resume.InvoiceResume;
import com.libera.app.moviment.Moviment;
import com.libera.app.user.User;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
    private String observation;
    @Column(columnDefinition = "TEXT")
    private String hashMsg;
    private String externalInvoiceNumber;
    private Boolean isExternal;
    private Boolean retention;
    private Boolean proformaTransformed;
    private Boolean faturaTransformedToRecibo;
    private Boolean faturaTransformedToNota;
    private Boolean faturaReciboTransformedToNota;

    private int number;
    private int year;

    private LocalDateTime invoiceDate;
    private LocalDate dueDate;
    private LocalDate paymentDate;

    private BigDecimal total;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal retentionAmount;
    private Double retentionPercentage;
    private Double discountPercentage;

    @Enumerated(EnumType.STRING)
    private InvoiceType invoiceType;
    @Enumerated(EnumType.STRING)
    private InvoiceStatus invoiceStatus;

    @Enumerated(EnumType.STRING)
    private InvoiceAnulationMotive anulationMotive;
    
    @Column(columnDefinition = "TEXT")
    private String anulationMotiveDescription;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceLine> invoiceLines;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InvoiceResume> invoiceResumes;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    private CustomerCompany customerCompany;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "bank_id", nullable = false)
    private Bank bank;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Moviment> moviments;

    @ManyToOne
    @JoinColumn(name = "parent_invoice_id")
    private Invoice invoiceParent;

}
