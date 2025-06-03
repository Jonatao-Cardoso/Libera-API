package com.libera.app.customer.customer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.customer.LogoStatus;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    @Value("${application.data-storage}")
    private String storagePath;

    @Transactional
    public String saveCustomer(CustomerRequest request, User user) {
        if (repository.existsByNif(request.getNif())) {
            throw new OperationNotPermittedException("Já existe um cliente com o NIF informado");
        }

        Customer customer = mapper.toCustomer(request, user.getCustomerCompany());
        return Base64Converter.numberToBase64(repository.save(customer).getId());
    }

    @Transactional
    public void updateCustomer(String customerId, CustomerRequest request) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        repository.save(mapper.updateCustomer(request, customer));
    }

    @Transactional
    public void deleteCustomer(String customerId) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        repository.delete(customer);
    }

    public List<CustomerResponse> findAllCustomersByCompany(User user) {
        return repository.findAllCustomersByCompany(user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toCustomerResponse(cliente)).toList();
    }

    public List<CustomerResponse> findAllCustomersBySearching(String search, User user) {
        return repository.findAllCustomersBySearching("%" + search + "%", user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toCustomerResponse(cliente)).toList();
    }

    public CustomerResponse findCustomerById(String customerId) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        return mapper.toCustomerResponse(customer);
    }

    @Transactional
    public void updateCustomerPicture(MultipartFile file, String customerId, User user)
            throws IOException {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        if (file == null || file.isEmpty()) {
            throw new OperationNotPermittedException(
                    "Selecione uma imagem para atualizar a identidade visual do cliente");
        }

        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));

        Files.createDirectories(
                Paths.get(storagePath + "/empresas/emp"
                        + (user.getCustomerCompany().getId() < 10 ? "0" + user.getCustomerCompany().getId()
                                : user.getCustomerCompany().getId())
                        + "/clientes/cliente"
                        + (customer.getId() < 10 ? "0" + customer.getId() : customer.getId())));

        String fileKey = storagePath + "/empresas/emp"
                + (user.getCustomerCompany().getId() < 10 ? "0" + user.getCustomerCompany().getId()
                        : user.getCustomerCompany().getId())
                + "/clientes/cliente"
                + (customer.getId() < 10 ? "0" + customer.getId() : customer.getId()) + "/logo" + extension;

        if (!extension.equals(".png") && !extension.equals(".jpg") && !extension.equals(".jpeg")) {
            throw new OperationNotPermittedException(
                    "Formato de imagem inválido. Selecione uma imagem no formato PNG, JPG ou JPEG");
        }

        try {
            if (customer.getLogoStatus().equals(LogoStatus.CUSTOM)) {
                Files.deleteIfExists(Paths.get(customer.getLogoFileName()));
            }

            Files.write(Paths.get(fileKey), file.getBytes());

            customer.setLogoStatus(LogoStatus.CUSTOM);
            customer.setLogoFileName(fileKey);
            customer.setLogoExtension(extension);

        } catch (IOException e) {
            e.printStackTrace();
            throw new OperationNotPermittedException("Erro ao atualizar a identidade visual do cliente");
        }

        repository.save(customer);
    }

}
