package com.libera.app.bank;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.customer.company.CustomerCompany;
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
    private BigDecimal currentBalance;
    private LocalDate openingBalanceDate;
    private Boolean defaultAccount;

    @Enumerated(EnumType.STRING)
    private BankType type;

    @ManyToOne
    @JoinColumn(name = "customer_company_id")
    private CustomerCompany customerCompany;
}
