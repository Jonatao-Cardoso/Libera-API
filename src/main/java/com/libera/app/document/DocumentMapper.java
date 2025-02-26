package com.libera.app.document;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.document.type.DocumentType;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

@Service
public class DocumentMapper {

    public Document toEntity(DocumentRequest request, CustomerCompany customer, DocumentType documentType, User user) {
        return Document.builder()
                .name(request.getName())
                .documentYear(request.getDocumentYear())
                .documentoMonth(request.getDocumentMonth())
                .documentType(documentType)
                .customerCompany(customer)
                .createdBy(user)
                .build();
    }

    public DocumentResponse toResponse(Document document) {
        String extension = document.getDocumentKey() != null ? document.getDocumentKey().substring(document.getDocumentKey().lastIndexOf(".")) : "";
        return DocumentResponse.builder()
                .documentId(Base64Converter.numberToBase64(document.getId()))
                .name(document.getName() + extension)
                .creationDate(document.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }

}
