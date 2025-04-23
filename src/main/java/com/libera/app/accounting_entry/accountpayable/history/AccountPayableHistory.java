package com.libera.app.accounting_entry.accountpayable.history;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.accounting_entry.accountpayable.AccountPayable;
import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;
import com.libera.app.bank.Bank;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "account_payables_history")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class AccountPayableHistory extends BaseEntity {
    @Enumerated(EnumType.STRING)
    private AccountPayableStatus status;
    private LocalDate issueDate;
    private BigDecimal value;

    @ManyToOne
    @JoinColumn(name = "bank_id")
    private Bank bank;

    @ManyToOne
    @JoinColumn(name = "account_payable_id", nullable = false)
    private AccountPayable accountPayable;
}
