package com.libera.app.document;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.user.User;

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
    public ResponseEntity<String> saveDocument(@RequestBody @Valid DocumentRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.saveDocument(request, user));
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocument(@RequestParam("document") MultipartFile document,
            @ModelAttribute UploadDocumentRequest request) throws B2Exception, IOException {
        service.uploadDocument(document, request);
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadDocument(@RequestParam("documentId") String documentId)
            throws B2Exception, IOException {
        Document document = service.getDocument(documentId);
        String fileName = document.getName()
                + document.getDocumentKey().substring(document.getDocumentKey().lastIndexOf("."));
        service.getDocument(documentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=" + fileName)
                .body(service.downloadDocument(document));
    }

    @GetMapping("/admin/{companyId}")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByRoot(
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByRoot(companyId));
    }

    @GetMapping("/admin/{companyId}/search")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByRootByName(
            @PathVariable("companyId") String companyId,
            @RequestParam(defaultValue = "%%", name = "name", required = true) String name) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByRootByName(companyId, name));
    }

    @GetMapping("/admin/{companyId}/type")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByRootByType(
            @PathVariable("companyId") String companyId,
            @RequestParam("documentTypeId") String documentTypeId) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByRootByType(companyId, documentTypeId));
    }

    @GetMapping("/admin/{companyId}/type/category")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByRootByCategory(
            @PathVariable("companyId") String companyId,
            @RequestParam("documentCategoryId") String documentCategoryId) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByRootByCategory(companyId, documentCategoryId));
    }

    @GetMapping("/customer/{companyId}")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByUser(
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByUser(companyId));
    }

    @GetMapping("/customer/{companyId}/search")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByUserByName(
        @PathVariable("companyId") String companyId,
        @RequestParam(defaultValue = "%%", name = "name", required = true) String name) {
    return ResponseEntity.ok(service.getAllDocumentsUploadedByUserByName(companyId, name));
}

    @GetMapping("/customer/{companyId}/type")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByUserByType(
            @PathVariable("companyId") String companyId,
            @RequestParam("documentTypeId") String documentTypeId) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByUserByType(companyId, documentTypeId));
    }

    @GetMapping("/customer/{companyId}/type/category")
    public ResponseEntity<List<DocumentResponse>> getAllDocumentsUploadedByUserByCategory(
            @PathVariable("companyId") String companyId,
            @RequestParam("documentCategoryId") String documentCategoryId) {
        return ResponseEntity.ok(service.getAllDocumentsUploadedByUserByCategory(companyId, documentCategoryId));
    }


    @GetMapping("/years")
    public ResponseEntity<List<Integer>> getAllYears() {
        return ResponseEntity.ok(service.getAllYears());
    }

}
