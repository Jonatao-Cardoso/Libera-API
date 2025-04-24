package com.libera.app.accounting_entry;

import java.math.BigDecimal;

import com.libera.app.accounting_entry.accountpayable.AccountPayableResponse;
import com.libera.app.accounting_entry.expense.ExpenseResponse;
import com.libera.app.accounting_entry.revenue.RevenueResponse;
import com.libera.app.accounting_entry.transference.TransferenceResponse;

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
public class AccountingEntryResponse {
    private String id;
    private Long idLong;

    private BigDecimal value;
    private MovimentType type;
    private String description;
    private Boolean hasDocumentAttached;
    private String fileName;
    private String date;

    private TransferenceResponse transference;
    private AccountPayableResponse accountPayable;
    private ExpenseResponse expense;
    private RevenueResponse revenue;
    
}
