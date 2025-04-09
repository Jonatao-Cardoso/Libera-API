package com.libera.app.invoice.resume;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InvoiceResumeRequest {
    private Double taxa;
    private BigDecimal incidencia;
    private BigDecimal imposto;
    private String descricao;
}
