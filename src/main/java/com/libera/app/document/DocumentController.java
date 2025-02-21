package com.libera.app.document;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/documents")
@RequiredArgsConstructor
@Tag(name = "Documentos", description = "API para gerir os documentos")
public class DocumentController {

    private final DocumentService service;

    @PostMapping
    public ResponseEntity<String> saveDocument(@RequestBody @Valid DocumentRequest request) {
        return ResponseEntity.ok(service.saveDocument(request));
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocument(@RequestParam("document") MultipartFile document,
            @ModelAttribute UploadDocumentRequest request) throws B2Exception, IOException {
        service.uploadDocument(document, request);
    }

    @GetMapping("/download")
    public ResponseEntity<String> downloadDocument(@RequestParam("documentId") String documentId)
            throws MalformedURLException, B2Exception {
        return ResponseEntity.ok(service.getDocument(documentId));
    }

    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getAllDocuments() {
        return ResponseEntity.ok(service.getAllDocuments());
    }

}
