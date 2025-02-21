package com.libera.app.document;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.document.type.DocumentType;
import com.libera.app.utils.Base64Converter;

@Service
public class DocumentMapper {

    public Document toEntity(DocumentRequest request, CustomerCompany customer, DocumentType documentType) {
        return Document.builder()
                .name(request.getName())
                .documentYear(request.getDocumentYear())
                .documentoMonth(request.getDocumentoMonth())
                .documentType(documentType)
                .customerCompany(customer)
                .build();
    }

    public DocumentResponse toResponse(Document document) {
        return DocumentResponse.builder()
                .documentId(Base64Converter.numberToBase64(document.getId()))
                .name(document.getName())
                .creationDate(document.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }

}
