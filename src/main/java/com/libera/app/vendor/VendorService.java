package com.libera.app.vendor;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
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
    public void updateVendor(String vendorId, VendorRequest request) {
        if (repository.existsByNif(request.getNif())) {
            throw new OperationNotPermittedException("Já existe um fornecedor com o NIF informado");
        }

        Vendor vendor = repository.findById(Base64Converter.base64ToNumber(vendorId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        repository.save(mapper.updateVendor(request, vendor));
    }

    @Transactional
    public void deleteVendor(String vendorId) {
        Vendor vendor = repository.findById(Base64Converter.base64ToNumber(vendorId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        repository.delete(vendor);
    }

    public List<VendorResponse> findAllVendorsByCompany(User user) {
        return repository.findAllVendorsByCompany(user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toVendorResponse(cliente, b2Service)).toList();
    }

    public List<VendorResponse> findAllVendorsBySearching(String search, User user) {
        return repository.findAllVendorsBySearching("%" + search + "%", user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toVendorResponse(cliente, b2Service)).toList();
    }

    public VendorResponse findVendorById(String vendorId) {
        Vendor vendor = repository.findById(Base64Converter.base64ToNumber(vendorId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        return mapper.toVendorResponse(vendor, b2Service);
    }

}
