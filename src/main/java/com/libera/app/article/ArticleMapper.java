package com.libera.app.article;

import org.springframework.stereotype.Service;

import com.libera.app.category.Category;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.tax.Tax;

@Service
public class ArticleMapper {

    public Article mapToEntity(ArticleRequest request, Tax tax, CustomerCompany customerCompany, Category category) {
        return Article.builder()
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .barcode(request.getBarcode())
                .type(request.getType())
                .logoStatus(LogoStatus.DEFAULT)
                .logoFileName("")
                .logoExtension("")
                .typeOfTax(tax)
                .category(category)
                .customerCompany(customerCompany)
                .build();
    }
}
