package com.libera.app.accounting_entry.revenue;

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
public class RevenueResponse {
    private String id;
    private String groupId;
    private String groupCode;
    private String groupDescription;
    private String subgroupId;
    private String subgroupCode;
    private String subgroupDescription;
    private String groupName;
    private String subgroupName;

    private String bankId;
    private String bankAcronym;
    private String bankNameAndNumber;
    private BigDecimal value;
    private String date;
}
