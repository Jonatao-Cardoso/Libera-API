package com.libera.app.document.type;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.document.category.DocumentoCategoryResponse;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentTypeService {

    private final DocumentTypeRepository repository;

    public List<DocumentTypeResponse> getAllDocumentType() {
        return repository.findAll().stream().map((type) -> {
            return DocumentTypeResponse.builder()
                    .documentTypeId(Base64Converter.numberToBase64(type.getId()))
                    .name(type.getName())
                    .category(DocumentoCategoryResponse.builder()
                            .documentCategoryId(Base64Converter.numberToBase64(type.getDocumentCategory().getId()))
                            .name(type.getDocumentCategory().getName())
                            .build())
                    .build();
        }).toList();
    }

    public List<DocumentTypeResponse> getAllDocumentTypeByCompanyId(User user) {
        return repository.findAllByCustomerCompaniesId(user.getCustomerCompany().getId()).stream().map((type) -> {
            return DocumentTypeResponse.builder()
                    .documentTypeId(Base64Converter.numberToBase64(type.getId()))
                    .name(type.getName())
                    .category(DocumentoCategoryResponse.builder()
                            .documentCategoryId(Base64Converter.numberToBase64(type.getDocumentCategory().getId()))
                            .name(type.getDocumentCategory().getName())
                            .build())
                    .build();
        }).toList();
    }

}
