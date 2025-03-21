package com.libera.app.accounting_entry.revenue;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.bank.Bank;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
    private String groupCode;
    private String groupDescription;
    private String subgroupCode;
    private String subgroupDescription;
    private String bankAcronym;
    private BigDecimal value;
    private String date;
}
