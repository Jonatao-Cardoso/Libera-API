package com.libera.app.accounting_entry.accountpayable.history;

import java.math.BigDecimal;

import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;
import com.libera.app.bank.BankResponse;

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
public class AccountPayableHistoryResponse {
    private AccountPayableStatus status;
    private String issueDate;
    private BigDecimal value;
    private BankResponse bank;
}
