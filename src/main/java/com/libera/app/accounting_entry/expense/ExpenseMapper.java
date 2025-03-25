package com.libera.app.accounting_entry.expense;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.classe.Classe;
import com.libera.app.conta.Conta;
import com.libera.app.tax.Tax;
import com.libera.app.utils.Base64Converter;

@Service
public class ExpenseMapper {

    public Expense toEntity(ExpenseRequest request, Bank bank, Tax tax, Classe group, Conta subgroup) {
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

    public ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(Base64Converter.numberToBase64(expense.getId()))
                .bankAcronym(expense.getBank().getBankAcronym())
                .groupCode(expense.getGroup().getCodigo())
                .groupDescription(expense.getGroup().getNome())
                .subgroupCode(expense.getSubgroup().getCodigo())
                .subgroupDescription(expense.getSubgroup().getNome())
                .typeOfTax(expense.getTypeOfTax().getMencao())
                .taxValue(expense.getTaxValue())
                .value(expense.getValue())
                .date(expense.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .discount(expense.getDiscount())
                .build();
    }

}
