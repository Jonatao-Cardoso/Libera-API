package com.libera.app.article;

import java.math.BigDecimal;

import com.libera.app.customer.LogoStatus;
import com.libera.app.tax.TaxResponse;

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
public class ArticleResponse {
    private String id;
    private String name;
    private String ref;
    private String categoryName;
    private String categoryId;
    private ArticleType type;
    private TaxResponse tax;
    private BigDecimal price;
    private String description;
    private String barcode;
    private LogoStatus logoStatus;
    private String logoUrl;
    private String logoExtension;
    private Boolean retention;
    private Double retentionPercentage;
}
