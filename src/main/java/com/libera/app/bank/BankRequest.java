package com.libera.app.bank;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BankRequest {
    @NotNull(message = "Selecione um banco na lista")
    @NotEmpty(message = "Selecione um banco na lista")
    @NotBlank(message = "Selecione um banco na lista")
    private String bankAcronym;
    @NotNull(message = "Selecione o tipo de conta")
    private AccountType accountType;
    @NotNull(message = "Selecione a natureza da conta")
    private AccountNature accountNature;
    @NotNull(message = "Informe o IBAN")
    @NotEmpty(message = "Informe o IBAN")
    @NotBlank(message = "Informe o IBAN")
    private String iban;
    @NotNull(message = "Informe o número da conta")
    @NotEmpty(message = "Informe o número da conta")
    @NotBlank(message = "Informe o número da conta")
    private String number;
    @NotNull(message = "Informe o titular da conta")
    @NotEmpty(message = "Informe o titular da conta")
    @NotBlank(message = "Informe o titular da conta")
    private String owner;
    private String agency;
    private String address;
    @NotNull(message = "Informe o saldo inicial")
    private BigDecimal openingBalance;
    private BigDecimal currentBalance;
    @NotNull(message = "Informe a data do saldo inicial")
    private LocalDate openingBalanceDate;
    private Boolean defaultAccount;
}
