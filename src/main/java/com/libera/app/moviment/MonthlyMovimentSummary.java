package com.libera.app.moviment;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MonthlyMovimentSummary {
    private int month;
    private BigDecimal totalIn;
    private BigDecimal totalOut;
}
