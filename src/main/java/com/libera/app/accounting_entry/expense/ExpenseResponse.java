package com.libera.app.accounting_entry.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.bank.Bank;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExpenseResponse {
    private String id;
    private String groupCode;
    private String groupDescription;
    private String subgroupCode;
    private String subgroupDescription;

    private String bankAcronym;
    private Tax typeOfTax;

    private BigDecimal taxValue;
    private BigDecimal value;

    private String date;
    private Double discount;
}
