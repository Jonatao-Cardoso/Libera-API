package com.libera.app.article;

import java.math.BigDecimal;

import com.libera.app.tax.Tax;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ArticleRequest {

    @NotNull(message = "Informe o nome do artigo")
    @NotBlank(message = "Informe o nome do artigo")
    @NotEmpty(message = "Informe o nome do artigo")
    private String name;
    @NotNull(message = "Informe o preço do artigo")
    private BigDecimal price;
    private String description;
    private String barcode;

    @NotNull(message = "Selecione o tipo de artigo")
    private ArticleType type;

    @NotNull(message = "Selecione o imposto aplicável")
    @NotBlank(message = "Selecione o imposto aplicável")
    @NotEmpty(message = "Selecione o imposto aplicável")
    private String taxId;
    @NotNull(message = "Selecione a categória do artigo")
    @NotBlank(message = "Selecione a categória do artigo")
    @NotEmpty(message = "Selecione a categória do artigo")
    private String categoryId;
}
