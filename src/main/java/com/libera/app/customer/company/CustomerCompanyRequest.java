package com.libera.app.customer.company;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.libera.app.customer.LogoStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCompanyRequest {
    @NotNull(message = "Informe o nome da empresa cliente")
    @NotEmpty(message = "Informe o nome da empresa cliente")
    @NotBlank(message = "Informe o nome da empresa cliente")
    private String companyName;
    @NotNull(message = "Informe o nif da empresa cliente")
    @NotEmpty(message = "Informe o nif da empresa cliente")
    @NotBlank(message = "Informe o nif da empresa cliente")
    private String companyNif;
    private String companyAddress;
    private LocalDate foundationDate;
    private BigDecimal companyCapital;
    private String comercialCertificate;
    private String taxOffice;
    private int numberOfEmployees;
    private String mainActivity;

    @NotNull(message = "Selecione o regime da empresa cliente")
    @NotEmpty(message = "Selecione o regime da empresa cliente")
    @NotBlank(message = "Selecione o regime da empresa cliente")
    private TaxRegime taxRegime;
    private LogoStatus logoStatus;

    private String logoLocation;
    private String logoExtension;
}
