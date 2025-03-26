package com.libera.app.moviment;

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
public class MovimentResponse {
    private String id;
    private String description;
    private BigDecimal entrada;
    private BigDecimal saida;
    private BigDecimal saldo;
    private DocumentType documentType;
    private String date;
}
