package com.libera.app.article;

import java.math.BigDecimal;

import com.libera.app.category.Category;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.tax.Tax;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Setter
@Getter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "articles")
public class Article extends BaseEntity {

    private String name;
    private BigDecimal price;
    private String description;
    private String barcode;

    @Enumerated(EnumType.STRING)
    private ArticleType type;
    @Enumerated(EnumType.STRING)
    private LogoStatus logoStatus;

    private Boolean retention;
    private Double retentionPercentage;

    private String logoFileName;
    private String logoExtension;

    @ManyToOne
    @JoinColumn(name = "tax_id")
    private Tax typeOfTax;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    private CustomerCompany customerCompany;

}
