package com.libera.app.accounting_entry.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.bank.Bank;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;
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

@Entity
@Table(name = "expenses")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Expense extends BaseEntity {
    @ManyToOne
    @JoinColumn(name = "accounting_entry_id", nullable = false)
    private AccountingEntry accountingEntry;

    @ManyToOne
    @JoinColumn(name = "subclasse_id", nullable = false)
    private Subclasse group;

    @ManyToOne
    @JoinColumn(name = "conta_id")
    private Conta subgroup;

    @ManyToOne
    @JoinColumn(name = "bank_id")
    private Bank bank;

    @ManyToOne
    @JoinColumn(name = "tax_id")
    private Tax typeOfTax;

    private BigDecimal taxValue;
    private BigDecimal value;

    private LocalDate date;

    private Double discount;
}
