package com.libera.app.accounting_entry.transference;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.bank.Bank;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "transferences")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Transference  extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "origin_bank_id", nullable = false)
    private Bank originBank;
    @ManyToOne
    @JoinColumn(name = "destination_bank_id", nullable = false)
    private Bank destinationBank;
    private LocalDate transferDate;
    @Column(precision = 10, scale = 2)
    private BigDecimal value;

    @OneToOne
    @JoinColumn(name = "accounting_entry_id", nullable = false)
    private AccountingEntry accountingEntry;

}
