package com.libera.app.customer.company;

import java.net.MalformedURLException;

import org.springframework.stereotype.Service;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.customer.LogoStatus;
import com.libera.app.document.category.DocumentoCategoryResponse;
import com.libera.app.document.type.DocumentTypeResponse;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

@Service
public class CustomerCompanyMapper {

        public CustomerCompanyResponse toResponse(CustomerCompany customerCompany, B2Service b2Service) {

                String logoUrl = "";
                try {
                        logoUrl = customerCompany.getLogoStatus().equals(LogoStatus.CUSTOM) ? b2Service
                                        .generatePresignedUrl(customerCompany.getLogoFileName()).toString()
                                        : b2Service
                                                        .generatePresignedUrl("libera/default-logo.png").toString();
                } catch (MalformedURLException | B2Exception e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                }

                return CustomerCompanyResponse.builder()
                                .companyId(Base64Converter.numberToBase64(customerCompany.getId()))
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
                                .logoUrl(logoUrl)
                                .logoExtension(customerCompany.getLogoExtension())
                                .allowedDocuments(customerCompany.getAllowedDocumentTypes().stream()
                                                .map(documentType -> DocumentTypeResponse.builder()
                                                                .documentTypeId(Base64Converter
                                                                                .numberToBase64(documentType.getId()))
                                                                .name(documentType.getName())
                                                                .category(
                                                                                DocumentoCategoryResponse.builder()
                                                                                                .documentCategoryId(
                                                                                                                Base64Converter
                                                                                                                                .numberToBase64(documentType
                                                                                                                                                .getDocumentCategory()
                                                                                                                                                .getId()))
                                                                                                .name(documentType
                                                                                                                .getDocumentCategory()
                                                                                                                .getName())
                                                                                                .build())
                                                                .build())
                                                .toList())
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
                                .logoStatus(LogoStatus.DEFAULT)
                                .build();
        }

        public CustomerCompany updateEntity(CustomerCompany customerCompany, CustomerCompanyRequest request) {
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

                return customerCompany;
        }
}
