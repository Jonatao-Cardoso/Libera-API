package com.libera.app.accounting_entry.expense;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.Util;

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

    public ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(Base64Converter.numberToBase64(expense.getId()))
                .bankId(Base64Converter.numberToBase64(expense.getBank().getId()))
                .bankAcronym(expense.getBank().getBankAcronym())
                .groupId(Base64Converter.numberToBase64(expense.getGroup().getId()))
                .subgroupId(expense.getSubgroup() != null ? Base64Converter.numberToBase64(expense.getSubgroup().getId()) : null)
                .groupCode(expense.getGroup().getCodigo())
                .groupDescription(expense.getGroup().getDescricao())
                .subgroupCode(expense.getSubgroup() != null ? expense.getSubgroup().getCodigo() : null)
                .subgroupDescription(expense.getSubgroup() != null ? expense.getSubgroup().getNome() : null)
                .bankNameAndNumber(expense.getBank().getBankAcronym().equals("CASH") ? Util.getBancoNome("CASH")
                        : Util.getBancoNome(expense.getBank().getBankAcronym()) + " - " + expense.getBank().getNumber())
                .groupName(expense.getGroup().getCodigo() + " " + expense.getGroup().getDescricao())
                .subgroupName(expense.getSubgroup() != null ? expense.getSubgroup().getCodigo() + " " + expense.getSubgroup().getNome() : "Não informado")
                .typeOfTaxId(Base64Converter.numberToBase64(expense.getTypeOfTax().getId()))
                .typeOfTax(expense.getTypeOfTax().getMencao())
                .taxValue(expense.getTaxValue())
                .value(expense.getValue())
                .date(expense.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .discount(expense.getDiscount())
                .build();
    }

    public void updateEntity(Expense expense, ExpenseRequest request, Bank bank, Tax tax, Subclasse group, Conta subgroup) {
        expense.setBank(bank);
        expense.setGroup(group);
        expense.setSubgroup(subgroup);
        expense.setTypeOfTax(tax);
        expense.setTaxValue(request.getTaxValue());
        expense.setDate(request.getDate());
        expense.setDiscount(request.getDiscount());
    }

}
