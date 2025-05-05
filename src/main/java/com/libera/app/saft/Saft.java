package com.libera.app.saft;

import java.time.LocalDate;

import com.libera.app.customer.company.CustomerCompany;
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
@Table(name = "saft")
public class Saft extends BaseEntity {

    @Column(columnDefinition = "TEXT")
    private String fileName;
    @Column(columnDefinition = "TEXT")
    private String fileKey;

    private LocalDate start;
    private LocalDate end;
    
    @ManyToOne
    @JoinColumn(name = "customer_company_id", nullable = false)
    private CustomerCompany customerCompany;

}
