package com.libera.app.bank;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.utils.Base64Converter;

@Service
public class BankMapper {

    public BankResponse toResponse(Bank bank) {
        return BankResponse.builder()
                .id(Base64Converter.numberToBase64(bank.getId()))
                .bankAcronym(bank.getBankAcronym())
                .accountType(bank.getAccountType())
                .accountNature(bank.getAccountNature())
                .iban(bank.getIban())
                .number(bank.getNumber())
                .owner(bank.getOwner())
                .agency(bank.getAgency())
                .address(bank.getAddress())
                .openingBalance(bank.getOpeningBalance())
                .currentBalance(bank.getCurrentBalance())
                .openingBalanceDate(bank.getOpeningBalanceDate() != null
                        ? bank.getOpeningBalanceDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        : null)
                .defaultAccount(bank.getDefaultAccount())
                .build();
    }

    public Bank toEntity(BankRequest request, CustomerCompany customerCompany) {
        return Bank.builder()
                .bankAcronym(request.getBankAcronym())
                .accountType(request.getAccountType())
                .accountNature(request.getAccountNature())
                .iban(request.getIban())
                .number(request.getNumber())
                .owner(request.getOwner())
                .agency(request.getAgency())
                .address(request.getAddress())
                .openingBalance(request.getOpeningBalance())
                .currentBalance(request.getOpeningBalance())
                .openingBalanceDate(request.getOpeningBalanceDate())
                .defaultAccount(request.getDefaultAccount())
                .customerCompany(customerCompany)
                .type(BankType.BANK)
                .build();
    }

    public void updateEntity(Bank bank, BankRequest request) {
        bank.setOwner(request.getOwner());
        bank.setAgency(request.getAgency());
        bank.setAddress(request.getAddress());
    }

}
