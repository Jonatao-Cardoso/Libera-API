package com.libera.app.customer.customer;

import java.net.MalformedURLException;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

@Service
public class CustomerMapper {

    public Customer toCustomer(CustomerRequest request, CustomerCompany customerCompany) {
        return Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .nif(request.getNif())
                .customerCompany(customerCompany)
                .type(request.getType())
                .logoStatus(LogoStatus.DEFAULT)
                .build();
    }

    public CustomerResponse toCustomerResponse(Customer customer, B2Service b2Service) {
        String logoUrl = "";
        try {
            logoUrl = customer.getLogoStatus().equals(LogoStatus.CUSTOM) ? b2Service
                    .generatePresignedUrl(customer.getLogoFileName()).toString()
                    : b2Service
                            .generatePresignedUrl("libera/default-logo.png").toString();
        } catch (MalformedURLException | B2Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return CustomerResponse.builder()
                .id(Base64Converter.numberToBase64(customer.getId()))
                .name(customer.getName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .address(customer.getAddress())
                .nif(customer.getNif())
                .type(customer.getType())
                .logoStatus(customer.getLogoStatus())
                .logoUrl(logoUrl)
                .createdAt(customer.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }

    public Customer updateCustomer(CustomerRequest request, Customer customer) {
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setNif(request.getNif());
        customer.setType(request.getType());

        return customer;
    }
}
