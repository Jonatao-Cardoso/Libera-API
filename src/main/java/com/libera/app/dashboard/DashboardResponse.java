package com.libera.app.dashboard;

import java.math.BigDecimal;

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
public class DashboardResponse {
    private BigDecimal totalReceivables;
    private BigDecimal totalPayables;
    private BigDecimal taxesToPay;

    public BigDecimal getTotalLucro() {
        return totalReceivables.subtract(totalPayables);
    }
}
