package com.libera.app.document;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.customer.company.CustomerCompanyRepository;
import com.libera.app.document.type.DocumentTypeRepository;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository repository;
    private final CustomerCompanyRepository companyRepository;
    private final DocumentTypeRepository typeRepository;
    private final B2Service b2Service;
    private final DocumentMapper mapper;

    @Transactional
    public String saveDocument(DocumentRequest request) {
        var company = companyRepository.findById(Base64Converter.base64ToNumber(request.getCustomerCompanyId()))
                .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada"));

        var type = typeRepository.findById(Base64Converter.base64ToNumber(request.getDocumentTypeId()))
                .orElseThrow(() -> new EntityNotFoundException("Tipo de documento não encontrado"));

        if (repository.existsByName(request.getName())) {
            throw new OperationNotPermittedException("Já existe um documento com esse nome");
        }

        var document = mapper.toEntity(request, company, type);

        repository.save(document);
        return Base64Converter.numberToBase64(document.getId());
    }

    @Transactional
    public void uploadDocument(MultipartFile file, UploadDocumentRequest request) throws B2Exception, IOException {
        if (file != null && !file.isEmpty()) {
            var company = companyRepository.findById(Base64Converter.base64ToNumber(request.getCustomerCompanyId()))
                    .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada"));

            var documentToUpdate = repository.findById(Base64Converter.base64ToNumber(request.getDocumentId()))
                    .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));

            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));

            b2Service.createDirectory("libera/empresas/emp"
                    + (company.getId() < 10 ? "0" + company.getId() : company.getId()) + "/documentos/");

            String documentKey = "libera/empresas/emp"
                    + (company.getId() < 10 ? "0" + company.getId() : company.getId()) + "/documentos/"
                    + (documentToUpdate.getId() < 10 ? "0" + documentToUpdate.getId() : documentToUpdate.getId())
                    + documentToUpdate.getName().replaceAll("/", "_") + extension;

            b2Service.uploadFile(documentKey, file.getBytes(), file.getContentType());

            documentToUpdate.setDocumentKey(documentKey);

            repository.save(documentToUpdate);
        } else {
            throw new OperationNotPermittedException("Não foi selecionado nenhum documento para upload");
        }
    }

    public String getDocument(String documentId) throws MalformedURLException, B2Exception {
        repository.findById(Base64Converter.base64ToNumber(documentId))
                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));

        //return b2Service.downloadFile(document.getDocumentKey());
        return b2Service.generatePresignedUrl(documentId).toString();
    }

    public List<DocumentResponse> getAllDocuments() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

}
