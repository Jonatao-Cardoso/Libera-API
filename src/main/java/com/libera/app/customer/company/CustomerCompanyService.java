package com.libera.app.customer.company;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerCompanyService {

    private final CustomerCompanyRepository repository;
    private final CustomerCompanyMapper mapper;

    @Transactional
    public String createCustomerCompany(CustomerCompanyRequest request) {
        CustomerCompany customerCompany = mapper.toEntity(request);
        return Base64Converter.numberToBase64(repository.save(customerCompany).getId());
    }

    @Transactional
    public void updateCustomerCompany(CustomerCompanyRequest request, String customerId) {
        CustomerCompany customerCompany = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new RuntimeException("Empresa cliente não encontrada"));
        mapper.updateEntity(customerCompany, request);
        repository.save(customerCompany);
    }

    public List<CustomerCompanyResponse> getCustomerCompany() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public List<CustomerCompanyResponse> getCustomerCompanyByName(String name) {
        return repository.findByCompanyNameContainingIgnoreCase(name).stream().map(mapper::toResponse).toList();
    }

    public CustomerCompanyResponse getCustomerCompanyById(String customerId) {
        return repository.findById(Base64Converter.base64ToNumber(customerId)).map(mapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Empresa cliente não encontrada"));
    }

}
