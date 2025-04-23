package com.libera.app.accounting_entry.accountpayable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistory;
import com.libera.app.classe.Classe;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;
import com.libera.app.utils.BaseEntity;
import com.libera.app.vendor.Vendor;

import jakarta.persistence.CascadeType;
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

@Entity
@Table(name = "account_payables")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class AccountPayable extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "subclasse_id", nullable = false)
    private Subclasse group;

    @ManyToOne
    @JoinColumn(name = "conta_id")
    private Conta subgroup;

    @ManyToOne
    @JoinColumn(name = "vendor_id", nullable = false)
    private Vendor vendor;

    @ManyToOne
    @JoinColumn(name = "accounting_entry_id", nullable = false)
    private AccountingEntry accountingEntry;

    @ManyToOne
    @JoinColumn(name = "tax_id")
    private Tax typeOfTax;

    private LocalDate issueDate;
    private LocalDate dueDate;

    private Boolean retention;

    private BigDecimal retentionValue;
    private BigDecimal taxValue;
    private BigDecimal totalValue;

    private Double discount;

    @Enumerated(EnumType.STRING)
    private EntryDocumentType documentType;
    @Enumerated(EnumType.STRING)
    private AccountPayableStatus status;

    @OneToMany(mappedBy = "accountPayable", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountPayableHistory> history;

}
