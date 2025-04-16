package com.libera.app.vendor;

import java.io.IOException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.customer.LogoStatus;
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

    @Transactional
    public void updateVendorPicture(MultipartFile file, String vendorId, User user) throws B2Exception, IOException {
        Vendor vendor = repository.findById(Base64Converter.base64ToNumber(vendorId))
                .orElseThrow(() -> new EntityNotFoundException("Fornecedor não encontrado"));

        if (file == null || file.isEmpty()) {
            throw new OperationNotPermittedException(
                    "Selecione uma imagem para atualizar a identidade visual do cliente");
        }

        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));

        b2Service.createDirectory("libera/empresas/emp"
                + (user.getCustomerCompany().getId() < 10 ? "0" + user.getCustomerCompany().getId()
                        : user.getCustomerCompany().getId())
                + "/fornecedores/fornecedor"
                + (vendor.getId() < 10 ? "0" + vendor.getId() : vendor.getId()) + "/");

        String fileKey = "libera/empresas/emp"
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
                b2Service.deleteFile(vendor.getLogoFileName());
            }

            b2Service.uploadFile(fileKey, file.getBytes(), file.getContentType());

            vendor.setLogoStatus(LogoStatus.CUSTOM);
            vendor.setLogoFileName(fileKey);
            vendor.setLogoExtension(extension);

        } catch (B2Exception | IOException e) {
            e.printStackTrace();
            throw new OperationNotPermittedException("Erro ao atualizar a identidade visual do cliente");
        }

        repository.save(vendor);
    }

}
