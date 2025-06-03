package com.libera.app.document;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.customer.company.CustomerCompanyRepository;
import com.libera.app.document.type.DocumentTypeRepository;
import com.libera.app.email.EmailService;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.FileUtils;
import com.resend.core.exception.ResendException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentService {

        private final DocumentRepository repository;
        private final CustomerCompanyRepository companyRepository;
        private final DocumentTypeRepository typeRepository;
        private final DocumentMapper mapper;
        private final EmailService emailService;

        @Value("${application.frontend.url}")
        private String frontendUrl;
        @Value("${application.data-storage}")
        private String storagePath;

        @Transactional
        public String saveDocument(DocumentRequest request, User user) {
                var company = companyRepository.findById(Base64Converter.base64ToNumber(request.getCustomerCompanyId()))
                                .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada"));

                var type = typeRepository.findById(Base64Converter.base64ToNumber(request.getDocumentTypeId()))
                                .orElseThrow(() -> new EntityNotFoundException("Tipo de documento não encontrado"));

                if (repository.existsByName(request.getName())) {
                        throw new OperationNotPermittedException("Já existe um documento com esse nome");
                }

                var document = mapper.toEntity(request, company, type, user);

                repository.save(document);
                return Base64Converter.numberToBase64(document.getId());
        }

        @Transactional
        public void uploadDocument(MultipartFile file, UploadDocumentRequest request) throws IOException {
                if (file != null && !file.isEmpty()) {
                        var company = companyRepository
                                        .findById(Base64Converter.base64ToNumber(request.getCustomerCompanyId()))
                                        .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada"));

                        var adminUser = company.getUsers()
                                        .stream()
                                        .filter(user -> user.getRoles()
                                                        .stream()
                                                        .anyMatch(role -> role.getName().equals("ADMIN")))
                                        .findFirst()
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Usuário administrador não encontrado"));

                        var documentToUpdate = repository
                                        .findById(Base64Converter.base64ToNumber(request.getDocumentId()))
                                        .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));

                        String extension = file.getOriginalFilename()
                                        .substring(file.getOriginalFilename().lastIndexOf("."));

                        Files.createDirectories(Paths.get(storagePath + "/empresas/emp"
                                        + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                        + "/documentos"));

                        String documentKey = storagePath + "/empresas/emp"
                                        + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                        + "/documentos/"
                                        + (documentToUpdate.getId() < 10 ? "0" + documentToUpdate.getId()
                                                        : documentToUpdate.getId())
                                        + documentToUpdate.getName().replaceAll("/", "_") + extension;

                        Files.write(Paths.get(documentKey), file.getBytes());

                        documentToUpdate.setDocumentKey(documentKey);

                        repository.save(documentToUpdate);

                        documentToUpdate.getCreatedBy().getRoles().stream()
                                        .filter(role -> role.getName().equals("ROOT"))
                                        .findFirst()
                                        .ifPresent(role -> {
                                                try {
                                                        emailService.sendEmail(Arrays.asList(adminUser.getEmail()),
                                                                        "Novo Documento Recebido",
                                                                        "alert-document",
                                                                        Map.of("fullname", adminUser.getFullname(),
                                                                                        "documentName",
                                                                                        file.getOriginalFilename(),
                                                                                        "companyName",
                                                                                        company.getCompanyName(),
                                                                                        "documentsUrl",
                                                                                        frontendUrl
                                                                                                        + "/cliente/contabilidade/documentos?currentTab=contabilista"));
                                                } catch (ResendException e) {
                                                        // TODO Auto-generated catch block
                                                        e.printStackTrace();
                                                }
                                        });
                } else {
                        throw new OperationNotPermittedException("Não foi selecionado nenhum documento para upload");
                }
        }

        public Document getDocument(String documentId) throws IOException {
                return repository.findById(Base64Converter.base64ToNumber(documentId))
                                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));
        }

        public byte[] downloadDocument(Document document) throws IOException {
                return FileUtils.readFileFromLocation(document.getDocumentKey());
        }

        public List<DocumentResponse> getAllDocumentsUploadedByRoot(String companyId) {
                return repository.findByCustomerCompanyAndRootUser(Base64Converter.base64ToNumber(companyId)).stream()
                                .map(mapper::toResponse).toList();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByUser(String companyId) {
                return repository.findByCustomerCompanyAndUser(Base64Converter.base64ToNumber(companyId)).stream()
                                .map(mapper::toResponse).toList();
        }

        public List<Integer> getAllYears() {
                return repository.findAllDistinctYears();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByRootByName(String companyId, String name) {
                return repository
                                .findByCustomerCompanyAndRootUserAndName(Base64Converter.base64ToNumber(companyId),
                                                "%" + name + "%")
                                .stream()
                                .map(mapper::toResponse).toList();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByRootByType(String companyId, String documentTypeId) {
                return repository
                                .findByCustomerCompanyAndRootUserAndDocumentTypeId(
                                                Base64Converter.base64ToNumber(companyId),
                                                Base64Converter.base64ToNumber(documentTypeId))
                                .stream()
                                .map(mapper::toResponse).toList();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByRootByCategory(String companyId,
                        String documentCategoryId) {
                return repository
                                .findByCustomerCompanyAndRootUserAndDocumentCategoryId(
                                                Base64Converter.base64ToNumber(companyId),
                                                Base64Converter.base64ToNumber(documentCategoryId))
                                .stream()
                                .map(mapper::toResponse).toList();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByUserByType(String companyId, String documentTypeId) {
                return repository
                                .findByCustomerCompanyAndUserAndDocumentTypeId(
                                                Base64Converter.base64ToNumber(companyId),
                                                Base64Converter.base64ToNumber(documentTypeId))
                                .stream()
                                .map(mapper::toResponse).toList();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByUserByName(String companyId, String name) {
                return repository
                                .findByCustomerCompanyAndUserAndName(Base64Converter.base64ToNumber(companyId),
                                                "%" + name + "%")
                                .stream()
                                .map(mapper::toResponse).toList();
        }

        public List<DocumentResponse> getAllDocumentsUploadedByUserByCategory(String companyId,
                        String documentCategoryId) {
                return repository
                                .findByCustomerCompanyAndUserAndDocumentCategoryId(
                                                Base64Converter.base64ToNumber(companyId),
                                                Base64Converter.base64ToNumber(documentCategoryId))
                                .stream()
                                .map(mapper::toResponse).toList();
        }

}
