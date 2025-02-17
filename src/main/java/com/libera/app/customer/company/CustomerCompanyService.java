package com.libera.app.customer.company;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.libera.app.documents.type.DocumentType;
import com.libera.app.documents.type.DocumentTypeRepository;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.user.User;
import com.libera.app.user.UserMapper;
import com.libera.app.user.UserRepository;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerCompanyService {

    private final CustomerCompanyRepository repository;
    private final UserRepository userRepository;
    private final CustomerCompanyMapper mapper;
    private final UserMapper userMapper;
    private final DocumentTypeRepository documentTypeRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String createCustomerCompany(CustomerCompanyRequest request) {
        CustomerCompany customerCompany = mapper.toEntity(request);
        repository.save(customerCompany);

        User user = userMapper.toEntity(request.getUser(), passwordEncoder, customerCompany);
        userRepository.save(user);

        Set<DocumentType> documentTypes = documentTypeRepository.findAllById(request.getAllowedDocumentIds().stream()
                .map(Base64Converter::base64ToNumber).toList()).stream().collect(HashSet::new, Set::add, Set::addAll);

        customerCompany.getAllowedDocumentTypes().addAll(documentTypes);

        repository.save(customerCompany);

        return Base64Converter.numberToBase64(customerCompany.getId());
    }

    @Transactional
    public void updateCustomerCompany(CustomerCompanyRequest request, String customerId) {
        CustomerCompany customerCompany = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));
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
                .orElseThrow(() -> new EntityNotFoundException("Empresa cliente não encontrada"));
    }

}
