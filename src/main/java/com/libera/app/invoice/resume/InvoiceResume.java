package com.libera.app.invoice.resume;

import java.math.BigDecimal;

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
@Table(name = "invoice_resumes")
public class InvoiceResume extends BaseEntity {

    private Double taxa;
    @Column(precision = 13, scale = 2)
    private BigDecimal incidencia;
    @Column(precision = 13, scale = 2)
    private BigDecimal imposto;
    private String descricao;

    @ManyToOne
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;
}
