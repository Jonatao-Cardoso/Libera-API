package com.libera.app.vendor;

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
public class VendorService {

    private final VendorRepository repository;
    private final VendorMapper mapper;

    @Value("${application.data-storage}")
    private String storagePath;

    @Transactional
    public String saveVendor(VendorRequest request, User user) {
        if (repository.existsByNif(request.getNif())) {
            throw new OperationNotPermittedException("Já existe um fornecedor com o NIF informado");
        }
        Vendor vendor = mapper.toVendor(request, user.getCustomerCompany());
        return Base64Converter.numberToBase64(repository.save(vendor).getId());
    }

    @Transactional
    public void updateVendor(String vendorId, VendorRequest request) {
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
                .map(cliente -> mapper.toVendorResponse(cliente)).toList();
    }

    public List<VendorResponse> findAllVendorsBySearching(String search, User user) {
        return repository.findAllVendorsBySearching("%" + search + "%", user.getCustomerCompany().getId()).stream()
                .map(cliente -> mapper.toVendorResponse(cliente)).toList();
    }

    public VendorResponse findVendorById(String vendorId) {
        Vendor vendor = repository.findById(Base64Converter.base64ToNumber(vendorId))
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

        return mapper.toVendorResponse(vendor);
    }

    @Transactional
    public void updateVendorPicture(MultipartFile file, String vendorId, User user) throws IOException {
        Vendor vendor = repository.findById(Base64Converter.base64ToNumber(vendorId))
                .orElseThrow(() -> new EntityNotFoundException("Fornecedor não encontrado"));

        if (file == null || file.isEmpty()) {
            throw new OperationNotPermittedException(
                    "Selecione uma imagem para atualizar a identidade visual do cliente");
        }

        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));

        Files.createDirectories(
                Paths.get(storagePath + "/empresas/emp"
                        + (user.getCustomerCompany().getId() < 10 ? "0" + user.getCustomerCompany().getId()
                                : user.getCustomerCompany().getId())
                        + "/fornecedores/fornecedor"
                        + (vendor.getId() < 10 ? "0" + vendor.getId() : vendor.getId())));

        String fileKey = storagePath + "/empresas/emp"
                + (user.getCustomerCompany().getId() < 10 ? "0" + user.getCustomerCompany().getId()
                        : user.getCustomerCompany().getId())
                + "/fornecedores/fornecedor"
                + (vendor.getId() < 10 ? "0" + vendor.getId() : vendor.getId()) + "/logo" + extension;

        if (!extension.equals(".png") && !extension.equals(".jpg") && !extension.equals(".jpeg")) {
            throw new OperationNotPermittedException(
                    "Formato de imagem inválido. Selecione uma imagem no formato PNG, JPG ou JPEG");
        }

        try {
            if (vendor.getLogoStatus().equals(LogoStatus.CUSTOM)) {
                Files.deleteIfExists(Paths.get(vendor.getLogoFileName()));

            }

            Files.write(Paths.get(fileKey), file.getBytes());

            vendor.setLogoStatus(LogoStatus.CUSTOM);
            vendor.setLogoFileName(fileKey);
            vendor.setLogoExtension(extension);

        } catch (IOException e) {
            e.printStackTrace();
            throw new OperationNotPermittedException("Erro ao atualizar a identidade visual do cliente");
        }

        repository.save(vendor);
    }

}
