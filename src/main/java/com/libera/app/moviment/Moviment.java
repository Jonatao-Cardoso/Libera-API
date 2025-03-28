package com.libera.app.moviment;

import java.beans.Transient;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.libera.app.accounting_entry.AccountingEntry;
import com.libera.app.bank.Bank;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
    @Enumerated(EnumType.STRING)
    private MovimentNature nature;

    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    @OneToOne(mappedBy = "moviment", cascade = CascadeType.ALL, orphanRemoval = true)
    private AccountingEntry accountingEntry;

    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    @JsonIgnore
    private CustomerCompany customerCompany;

    @ManyToOne
    @JoinColumn(name = "bank_id", nullable = false)
    private Bank bank;

    @Transient
    public BigDecimal getSaldo() {
        return entrada.subtract(saida);
    }
}
