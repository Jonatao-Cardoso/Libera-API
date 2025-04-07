package com.libera.app.vendor;

import java.net.MalformedURLException;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.customer.customer.Customer;
import com.libera.app.customer.customer.CustomerRequest;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

@Service
public class VendorMapper {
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

    public VendorResponse toVendorResponse(Vendor vendor, B2Service b2Service) {
        String logoUrl = "";
        try {
            logoUrl = vendor.getLogoStatus().equals(LogoStatus.CUSTOM) ? b2Service
                    .generatePresignedUrl(vendor.getLogoFileName()).toString()
                    : b2Service
                            .generatePresignedUrl("libera/default-logo.png").toString();
        } catch (MalformedURLException | B2Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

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
