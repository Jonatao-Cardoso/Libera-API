package com.libera.app.category;

import org.springframework.stereotype.Service;

import com.libera.app.article.ArticleMapper;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

@Service
public class CategoryMapper {
    public CategoryResponse toResponse(Category category, ArticleMapper mapper, B2Service b2Service) {
        return CategoryResponse.builder()
                .id(Base64Converter.numberToBase64(category.getId()))
                .name(category.getName())
                .ref(category.getRef())
                .articles(category.getArticles().stream()
                        .map(article -> mapper.mapToResponse(article, b2Service))
                        .toList())
                .build();
    }

    public Category toEntity(CategoryRequest categoryRequest, CustomerCompany customerCompany) {
        return Category.builder()
                .name(categoryRequest.getName())
                .ref(categoryRequest.getRef())
                .customerCompany(customerCompany)
                .build();
    }

}
