package com.libera.app.invoice.lines;

import java.math.BigDecimal;

import com.libera.app.article.Article;
import com.libera.app.invoice.Invoice;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "invoice_lines")
public class InvoiceLine extends BaseEntity {

    private String description;

    @Column(precision = 13, scale = 2)
    private BigDecimal value;
    @Column(precision = 13, scale = 2)
    private BigDecimal value_total;

    private String motive_exclusion;

    private Integer quantity;
    private Double iva_percentage;
    private Boolean ivaIncluded;
    private Boolean retention;
    private Double retention_percentage;
    private Double discount_percentage;    

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne
    @JoinColumn(name = "article_id", nullable = false)
    private Article article;
}
