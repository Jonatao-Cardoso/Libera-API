package com.libera.app.accounting_entry.expense;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.tax.Tax;

@Service
public class ExpenseMapper {

    public Expense toEntity(ExpenseRequest request, Bank bank, Tax tax) {
        return Expense.builder()
                .bank(bank)
                .typeOfTax(tax)
                .taxValue(request.getTaxValue())
                .value(request.getValue())
                .date(request.getDate())
                .discount(request.getDiscount())
                .build();
    }

}
