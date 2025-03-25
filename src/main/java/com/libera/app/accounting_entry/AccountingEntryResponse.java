package com.libera.app.accounting_entry;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.accounting_entry.accountpayable.AccountPayable;
import com.libera.app.accounting_entry.accountpayable.AccountPayableResponse;
import com.libera.app.accounting_entry.expense.Expense;
import com.libera.app.accounting_entry.expense.ExpenseResponse;
import com.libera.app.accounting_entry.revenue.Revenue;
import com.libera.app.accounting_entry.revenue.RevenueResponse;
import com.libera.app.accounting_entry.transference.Transference;
import com.libera.app.accounting_entry.transference.TransferenceResponse;
import com.libera.app.customer.company.CustomerCompany;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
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
