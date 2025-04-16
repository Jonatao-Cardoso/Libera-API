package com.libera.app.customer.customer;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.services.B2Service;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;
    private final B2Service b2Service;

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
                .map(cliente -> mapper.toCustomerResponse(cliente, b2Service)).toList();
    }

    public List<CustomerResponse> findAllCustomersBySearching(String search, User user) {
        return repository.findAllCustomersBySearching("%" + search + "%", user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toCustomerResponse(cliente, b2Service)).toList();
    }

    public CustomerResponse findCustomerById(String customerId) {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        return mapper.toCustomerResponse(customer, b2Service);
    }

    @Transactional
    public void updateCustomerPicture(MultipartFile file, String customerId, User user)
            throws B2Exception, IOException {
        Customer customer = repository.findById(Base64Converter.base64ToNumber(customerId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        if (file == null || file.isEmpty()) {
            throw new OperationNotPermittedException(
                    "Selecione uma imagem para atualizar a identidade visual do cliente");
        }

        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));

        b2Service.createDirectory("libera/empresas/emp"
                + (user.getCustomerCompany().getId() < 10 ? "0" + user.getCustomerCompany().getId()
                        : user.getCustomerCompany().getId())
                + "/clientes/cliente"
                + (customer.getId() < 10 ? "0" + customer.getId() : customer.getId()) + "/");

        String fileKey = "libera/empresas/emp"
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
                b2Service.deleteFile(customer.getLogoFileName());
            }

            b2Service.uploadFile(fileKey, file.getBytes(), file.getContentType());

            customer.setLogoStatus(LogoStatus.CUSTOM);
            customer.setLogoFileName(fileKey);
            customer.setLogoExtension(extension);

        } catch (B2Exception | IOException e) {
            e.printStackTrace();
            throw new OperationNotPermittedException("Erro ao atualizar a identidade visual do cliente");
        }

        repository.save(customer);
    }

}
