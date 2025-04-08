package com.libera.app.category;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public void createCategory(CategoryRequest categoryRequest, CustomerCompany customerCompany) {
        var category = Category.builder()
                .name(categoryRequest.getName())
                .ref(categoryRequest.getRef())
                .customerCompany(customerCompany)
                .build();
        checks(category);
        categoryRepository.save(category);
    }

    @Transactional
    public void updateCategory(String categoryId, CategoryRequest categoryRequest) {
        var category = categoryRepository.findById(Base64Converter.base64ToNumber(categoryId))
                .orElseThrow(() -> new EntityNotFoundException("Categória não encontrada"));

        if (!categoryRequest.getRef().equals(category.getRef())) {
            checks(category);
        }

        category.setName(categoryRequest.getName());
        category.setRef(categoryRequest.getRef());
        categoryRepository.save(category);
    }

    private void checks(Category category) {
        if (categoryRepository.existsByRef(category.getRef())) {
            throw new OperationNotPermittedException("Já existe uma categória com a referência informada");
        }
    }

    public CategoryResponse getCategory(String categoryId) {
        var category = categoryRepository.findById(Base64Converter.base64ToNumber(categoryId))
                .orElseThrow(() -> new EntityNotFoundException("Categória não encontrada"));

        return CategoryResponse.builder()
                .id(Base64Converter.numberToBase64(category.getId()))
                .name(category.getName())
                .ref(category.getRef())
                .build();
    }

    public List<CategoryResponse> getAllCategories(CustomerCompany customerCompany) {
        return categoryRepository.findAllByCustomerCompanyId(customerCompany.getId()).stream()
                .map(category -> CategoryResponse.builder()
                        .id(Base64Converter.numberToBase64(category.getId()))
                        .name(category.getName())
                        .ref(category.getRef())
                        .build())
                .toList();
    }

    public void deleteCategory(String categoryId) {
        var category = categoryRepository.findById(Base64Converter.base64ToNumber(categoryId))
                .orElseThrow(() -> new EntityNotFoundException("Categória não encontrada"));

        if (!category.getArticles().isEmpty()) {
            throw new OperationNotPermittedException("Não é possível apagar uma categoria com artigos associados");
        }

        categoryRepository.delete(category);
    }

}
