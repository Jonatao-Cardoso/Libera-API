package com.libera.app.moviment;

import java.math.BigDecimal;

import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "moviments")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Moviment extends BaseEntity {
    private String description;
    private BigDecimal entrada;
    private BigDecimal saida;
    private BigDecimal saldo;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @OneToOne(mappedBy = "moviment")
    private AccountingEntry accountingEntry;
}
