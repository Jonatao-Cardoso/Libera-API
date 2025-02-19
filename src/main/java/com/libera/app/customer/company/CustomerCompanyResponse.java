package com.libera.app.customer.company;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.libera.app.customer.LogoStatus;
import com.libera.app.documents.type.DocumentTypeResponse;
import com.libera.app.user.UserResponse;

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
public class CustomerCompanyResponse {
    private String companyId;
    private String companyName;
    private String companyNif;
    private String companyAddress;
    private LocalDate foundationDate;
    private BigDecimal companyCapital;
    private String comercialCertificate;
    private String taxOffice;
    private int numberOfEmployees;
    private String mainActivity;
    
    private TaxRegime taxRegime;
    private LogoStatus logoStatus;

    private String logoLocation;
    private String logoExtension;

    private List<DocumentTypeResponse> allowedDocuments;
    private UserResponse user;
}
