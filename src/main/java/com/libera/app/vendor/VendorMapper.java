package com.libera.app.vendor;

import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.utils.Base64Converter;

@Service
public class VendorMapper {
    @Value("${application.backend.url}")
    private String backendUrl;

    public Vendor toVendor(VendorRequest request, CustomerCompany customerCompany) {
        return Vendor.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .nif(request.getNif())
                .customerCompany(customerCompany)
                .logoStatus(LogoStatus.DEFAULT)
                .build();
    }

    public VendorResponse toVendorResponse(Vendor vendor) {
        String logoUrl = vendor.getLogoStatus() == LogoStatus.DEFAULT
                ? backendUrl + "/public/files/download?file=./uploads/default-article.jpg"
                : backendUrl + "/public/files/download?file="
                        + vendor.getLogoFileName();

        return VendorResponse.builder()
                .id(Base64Converter.numberToBase64(vendor.getId()))
                .name(vendor.getName())
                .email(vendor.getEmail())
                .phone(vendor.getPhone())
                .address(vendor.getAddress())
                .nif(vendor.getNif())
                .logoStatus(vendor.getLogoStatus())
                .logoUrl(logoUrl)
                .createdAt(vendor.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }

    public Vendor updateVendor(VendorRequest request, Vendor vedndor) {
        vedndor.setName(request.getName());
        vedndor.setEmail(request.getEmail());
        vedndor.setPhone(request.getPhone());
        vedndor.setAddress(request.getAddress());
        vedndor.setNif(request.getNif());

        return vedndor;
    }
}
