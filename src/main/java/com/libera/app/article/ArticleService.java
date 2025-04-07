package com.libera.app.article;

import org.springframework.stereotype.Service;

import com.libera.app.category.CategoryRepository;
import com.libera.app.services.B2Service;
import com.libera.app.tax.TaxRepository;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository repository;
    private final ArticleMapper mapper;
    private final CategoryRepository categoryRepository;
    private final TaxRepository taxRepository;
    private final B2Service b2Service;

    @Transactional
    public String createArticle(ArticleRequest request, User user) {
        var tax = taxRepository.findById(Base64Converter.base64ToNumber(request.getTaxId()))
                .orElseThrow(() -> new EntityNotFoundException("Imposto não encontrado"));

        var category = categoryRepository.findById(Base64Converter.base64ToNumber(request.getCategoryId()))
                .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada"));

        var article = mapper.mapToEntity(request, tax, user.getCustomerCompany(), category);

        return Base64Converter.numberToBase64(repository.save(article).getId());
    }

}
