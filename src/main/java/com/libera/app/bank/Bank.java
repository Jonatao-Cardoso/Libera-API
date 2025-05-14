package com.libera.app.bank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.moviment.Moviment;
import com.libera.app.utils.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "banks")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Bank extends BaseEntity {
    private String bankAcronym;
    private AccountType accountType;
    private AccountNature accountNature;
    private String iban;
    private String number;
    private String owner;
    private String agency;
    private String address;
    private BigDecimal openingBalance;
    private LocalDate openingBalanceDate;
    private Boolean defaultAccount;

    @Enumerated(EnumType.STRING)
    private BankType type;

    @ManyToOne
    @JoinColumn(name = "customer_company_id")
    private CustomerCompany customerCompany;

    @OneToMany(mappedBy = "bank")
    private List<Moviment> moviments;

    @Transient
    public BigDecimal calculateBalance() {
        if (moviments == null || moviments.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalEntrada = moviments.stream()
                .map(Moviment::getEntrada)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSaida = moviments.stream()
                .map(Moviment::getSaida)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalEntrada.subtract(totalSaida);
    }
}
