package com.libera.app.document.category;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/documents/category")
@Tag(name = "Categoria de Documento", description = "API para categorias de documentos")
@RequiredArgsConstructor
public class DocumentCategoryController {

    private final DocumentCategoryService service;

    @GetMapping
    public ResponseEntity<List<DocumentCategoryResponse>> getAllDocumentCategories() {
        return ResponseEntity.ok(service.getAllDocumentCategories());
    }

}
