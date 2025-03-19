package com.libera.app.accounting_entry;

import com.libera.app.accounting_entry.accountpayable.AccountPayableRequest;
import com.libera.app.accounting_entry.expense.ExpenseRequest;
import com.libera.app.accounting_entry.revenue.RevenueRequest;
import com.libera.app.accounting_entry.transference.TransferenceRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountingEntryRequest {
    @NotNull(message = "Selecione um tipo de lançamento")
    private MovimentType type;
    private String description;

    @Valid
    private TransferenceRequest transference;
    @Valid
    private AccountPayableRequest accountPayable;
    @Valid
    private ExpenseRequest expense;
    @Valid
    private RevenueRequest revenue;
}
