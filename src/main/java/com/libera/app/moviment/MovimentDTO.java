package com.libera.app.moviment;

import java.math.BigDecimal;
import java.util.List;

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
public class MovimentDTO {
    private BigDecimal entrada;
    private BigDecimal saida;
    private BigDecimal saldo;
    private List<MovimentResponse> moviments;
}
