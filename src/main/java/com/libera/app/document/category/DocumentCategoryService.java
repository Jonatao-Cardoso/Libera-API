package com.libera.app.document.category;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentCategoryService {

    private final DocumentCategoryRepository repository;

    public List<DocumentCategoryResponse> getAllDocumentCategories() {
        return repository.findAll().stream().map((category) -> DocumentCategoryResponse.builder()
                .id(Base64Converter.numberToBase64(category.getId()))
                .name(category.getName())
                .build()).toList();
    }

}
