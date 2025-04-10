package com.libera.app.tax;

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
public class TaxResponse {
    private String id;
    private String codigo;
    private String descricao;
    private String norma;
    private String mencao;
    private boolean free;
    private Double rate;
}
