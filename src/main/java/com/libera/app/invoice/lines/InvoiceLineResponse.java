package com.libera.app.invoice.lines;

import java.math.BigDecimal;

import com.libera.app.article.ArticleResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class InvoiceLineResponse {
    private String id;
    private String description;
    private BigDecimal price;
    private BigDecimal total;
    private Integer quantity;
    private Double ivaPercentage;
    private Boolean retention;
    private Boolean iva;
    private Double retentionPercentage;
    private Double discountPercentage;
    private String categoryRef;
    private String motiveExclusion;
    private ArticleResponse article;
}
