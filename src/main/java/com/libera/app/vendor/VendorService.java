package com.libera.app.vendor;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.invoice.customer.Customer;
import com.libera.app.invoice.customer.CustomerResponse;
import com.libera.app.services.B2Service;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorRepository repository;
    private final VendorMapper mapper;
    private final B2Service b2Service;

    @Transactional
    public String saveVendor(VendorRequest request, User user) {
        Vendor vendor = mapper.toVendor(request, user.getCustomerCompany());
        return Base64Converter.numberToBase64(repository.save(vendor).getId());
    }

    @Transactional
    public void updateVendor(String customerId, VendorRequest request) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        repository.save(mapper.updateVendor(request, customer));
    }

    @Transactional
    public void deleteCustomer(String customerId) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        repository.delete(customer);
    }

    public List<CustomerResponse> findAllCustomersByCompany(User user) {
        return repository.findAllCustomersByCompany(user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toCustomerResponse(cliente, b2Service)).toList();
    }

    public List<CustomerResponse> findAllCustomersBySearching(String search, User user) {
        return repository.findAllCustomersBySearching(search, user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toCustomerResponse(cliente, b2Service)).toList();
    }

    public CustomerResponse findCustomerById(String customerId) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        return mapper.toCustomerResponse(customer, b2Service);
    }

}


