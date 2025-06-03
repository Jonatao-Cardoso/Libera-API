package com.libera.app.accounting_entry;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.accounting_entry.accountpayable.AccountPayable;
import com.libera.app.accounting_entry.expense.Expense;
import com.libera.app.accounting_entry.revenue.Revenue;
import com.libera.app.accounting_entry.transference.Transference;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.moviment.Moviment;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "accounting_entries")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class AccountingEntry extends BaseEntity {

    @Column(precision = 10, scale = 2)
    private BigDecimal value;

    @Enumerated(EnumType.STRING)
    private MovimentType type; // TRANSFERENCE, EXPENSE, REVENUE, ACCOUNT_PAYABLE

    private String fileName;
    private String attachmentFileKey;
    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean hasDocumentAttached;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    @JsonIgnore
    private CustomerCompany customerCompany;

    @OneToOne(mappedBy = "accountingEntry")
    @JoinColumn(name = "transference_id")
    @JsonIgnore
    private Transference transference;

    @OneToOne(mappedBy = "accountingEntry")
    @JoinColumn(name = "account_payable_id")
    @JsonIgnore
    private AccountPayable accountPayable;

    @OneToOne(mappedBy = "accountingEntry")
    @JoinColumn(name = "expense_id")
    @JsonIgnore
    private Expense expense;

    @OneToOne(mappedBy = "accountingEntry")
    @JoinColumn(name = "revenue_id")
    @JsonIgnore
    private Revenue revenue;

    @OneToMany(mappedBy = "accountingEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Moviment> moviments;

}
