package com.libera.app.accounting_entry.expense;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;

@Service
public class ExpenseMapper {

    public Expense toEntity(ExpenseRequest request, Bank bank, Tax tax, Subclasse group, Conta subgroup) {
        return Expense.builder()
                .bank(bank)
                .group(group)
                .subgroup(subgroup)
                .typeOfTax(tax)
                .taxValue(request.getTaxValue())
                .value(request.getValue())
                .date(request.getDate())
                .discount(request.getDiscount())
                .build();
    }

}
