package com.libera.app.accounting_entry.accountpayable;

import java.math.BigDecimal;
import java.util.List;

import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistoryResponse;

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
public class AccountPayableResponse {
    private String id;
    private String groupId;
    private String groupCode;
    private String groupDescription;
    private String subgroupId;
    private String subgroupCode;
    private String subgroupDescription;
    private String vendorId;
    private String vendorName;
    private String typeOfTaxId;
    private String typeOfTax;
    private String issueDate;
    private String dueDate;
    private Boolean retention;
    private BigDecimal retentionValue;
    private BigDecimal taxValue;
    private BigDecimal totalValue;
    private Double discount;
    private EntryDocumentType documentType;
    private AccountPayableStatus status;
    private List<AccountPayableHistoryResponse> history;

    private String groupName;
    private String subgroupName;
    private String statusText;
}
