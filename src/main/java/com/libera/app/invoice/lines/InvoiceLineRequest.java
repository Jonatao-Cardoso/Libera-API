package com.libera.app.invoice.lines;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class InvoiceLineRequest {

    private String id;
    @NotNull(message = "Uma ou mais linhas não têm um artigo selecionado")
    @NotEmpty(message = "Uma ou mais linhas não têm um artigo selecionado")
    @NotBlank(message = "Uma ou mais linhas não têm um artigo selecionado")
    private String articleId;
    private String description;
    @NotNull(message = "Uma ou mais linhas não têm um artigo selecionado")
    @Positive(message = "Uma ou mais linhas não têm um artigo selecionado")
    private BigDecimal price;
    private BigDecimal total;
    @NotNull(message = "Uma ou mais linhas não têm uma quantidade válida")
    @Positive(message = "Uma ou mais linhas não têm uma quantidade válida")
    private Integer quantity;
    private Boolean iva;
    private Double ivaPercentage;
    private Boolean retention;
    private Double retentionPercentage;
    private String motiveExclusion;
    private Double discountPercentage;

}
