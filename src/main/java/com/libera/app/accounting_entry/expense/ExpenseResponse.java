package com.libera.app.accounting_entry.expense;

import java.math.BigDecimal;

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
public class ExpenseResponse {
    private String id;
    private String groupId;
    private String groupCode;
    private String groupDescription;
    private String subgroupId;
    private String subgroupCode;
    private String subgroupDescription;
    private String groupName;
    private String subgroupName;

    private String bankNameAndNumber;

    private String bankId;
    private String bankAcronym;
    private String typeOfTaxId;
    private String typeOfTax;

    private BigDecimal taxValue;
    private BigDecimal value;

    private String date;
    private Double discount;
}
