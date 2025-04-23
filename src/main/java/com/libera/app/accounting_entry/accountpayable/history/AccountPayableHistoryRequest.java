package com.libera.app.accounting_entry.accountpayable.history;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AccountPayableHistoryRequest {
    @NotNull(message = "Selecione um estado")
    private AccountPayableStatus status;
    @NotNull(message = "Informe a data de emissão")
    private LocalDate issueDate;
    @NotNull(message = "Informe o valor a ser pago")
    private BigDecimal value;
    private String bankId;
}
