package com.libera.app.moviment;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.bank.Bank;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.invoice.Invoice;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "moviments")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Moviment extends BaseEntity {
    private String description;
    private BigDecimal entrada;
    private BigDecimal saida;
    @Enumerated(EnumType.STRING)
    private MovimentNature nature; // IN or OUT

    private LocalDate movimentDate;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "accounting_entry_id")
    @JsonIgnore
    private AccountingEntry accountingEntry;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id")
    @JsonIgnore
    private Invoice invoice;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    @JsonIgnore
    private CustomerCompany customerCompany;

    @ManyToOne
    @JoinColumn(name = "bank_id", nullable = false)
    private Bank bank;
}
