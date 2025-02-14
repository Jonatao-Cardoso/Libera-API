package com.libera.app.customer.company;

import org.springframework.stereotype.Service;

@Service
public class CustomerCompanyMapper {

    public CustomerCompanyResponse toResponse(CustomerCompany customerCompany) {
        return CustomerCompanyResponse.builder()
                .companyName(customerCompany.getCompanyName())
                .companyNif(customerCompany.getCompanyNif())
                .companyAddress(customerCompany.getCompanyAddress())
                .foundationDate(customerCompany.getFoundationDate())
                .companyCapital(customerCompany.getCompanyCapital())
                .comercialCertificate(customerCompany.getComercialCertificate())
                .taxOffice(customerCompany.getTaxOffice())
                .numberOfEmployees(customerCompany.getNumberOfEmployees())
                .mainActivity(customerCompany.getMainActivity())
                .taxRegime(customerCompany.getTaxRegime())
                .logoStatus(customerCompany.getLogoStatus())
                .logoLocation(customerCompany.getLogoLocation())
                .logoExtension(customerCompany.getLogoExtension())
                .build();
    }

    public CustomerCompany toEntity(CustomerCompanyRequest request) {
        return CustomerCompany.builder()
                .companyName(request.getCompanyName())
                .companyNif(request.getCompanyNif())
                .companyAddress(request.getCompanyAddress())
                .foundationDate(request.getFoundationDate())
                .companyCapital(request.getCompanyCapital())
                .comercialCertificate(request.getComercialCertificate())
                .taxOffice(request.getTaxOffice())
                .numberOfEmployees(request.getNumberOfEmployees())
                .mainActivity(request.getMainActivity())
                .taxRegime(request.getTaxRegime())
                .logoStatus(request.getLogoStatus())
                .logoLocation(request.getLogoLocation())
                .logoExtension(request.getLogoExtension())
                .build();
    }

    public void updateEntity(CustomerCompany customerCompany, CustomerCompanyRequest request) {
        customerCompany.setCompanyName(request.getCompanyName());
        customerCompany.setCompanyNif(request.getCompanyNif());
        customerCompany.setCompanyAddress(request.getCompanyAddress());
        customerCompany.setFoundationDate(request.getFoundationDate());
        customerCompany.setCompanyCapital(request.getCompanyCapital());
        customerCompany.setComercialCertificate(request.getComercialCertificate());
        customerCompany.setTaxOffice(request.getTaxOffice());
        customerCompany.setNumberOfEmployees(request.getNumberOfEmployees());
        customerCompany.setMainActivity(request.getMainActivity());
        customerCompany.setTaxRegime(request.getTaxRegime());
    }
}
