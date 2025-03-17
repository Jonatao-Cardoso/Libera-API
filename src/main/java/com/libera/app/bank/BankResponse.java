package com.libera.app.bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BankResponse {
    private String id;
    private String bankAcronym;
    private AccountType accountType;
    private AccountNature accountNature;
    private String iban;
    private String number;
    private String owner;
    private String agency;
    private String address;
    private BigDecimal openingBalance;
    private BigDecimal currentBalance;
    private String openingBalanceDate;
    private Boolean defaultAccount;
}
