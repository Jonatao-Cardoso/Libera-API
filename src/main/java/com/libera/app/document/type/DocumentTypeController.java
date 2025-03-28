package com.libera.app.document.type;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/documents/type")
@Tag(name = "Tipo de Documento", description = "API para tipo de documento")
@RequiredArgsConstructor
public class DocumentTypeController {

    private final DocumentTypeService service;

    @GetMapping
    public ResponseEntity<List<DocumentTypeResponse>> getAllDocumentType() {
        return ResponseEntity.ok(service.getAllDocumentType());
    }

    @GetMapping("/company")
    public ResponseEntity<List<DocumentTypeResponse>> getAllDocumentTypeByCompanyId(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAllDocumentTypeByCompanyId(user));
    }
}
