package com.libera.app.article;

import java.net.MalformedURLException;

import org.springframework.stereotype.Service;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.category.Category;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.services.B2Service;
import com.libera.app.tax.Tax;
import com.libera.app.tax.TaxResponse;
import com.libera.app.utils.Base64Converter;

@Service
public class ArticleMapper {

    public Article mapToEntity(ArticleRequest request, Tax tax, CustomerCompany customerCompany, Category category) {
        return Article.builder()
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .barcode(request.getBarcode())
                .retention(request.getRetention())
                .retentionPercentage(6.5)
                .type(request.getType())
                .logoStatus(LogoStatus.DEFAULT)
                .logoFileName("")
                .logoExtension("")
                .typeOfTax(tax)
                .category(category)
                .customerCompany(customerCompany)
                .build();
    }

    public void updateEntity(Article article, ArticleRequest request, Tax tax, Category category) {
        article.setName(request.getName());
        article.setPrice(request.getPrice());
        article.setDescription(request.getDescription());
        article.setBarcode(request.getBarcode());
        article.setRetention(request.getRetention());
        article.setRetentionPercentage(6.5);
        article.setType(request.getType());
        article.setTypeOfTax(tax);
        article.setCategory(category);
    }    

    public ArticleResponse mapToResponse(Article article, B2Service b2Service) {
        String logoUrl = "";
        try {
            logoUrl = article.getLogoStatus().equals(LogoStatus.CUSTOM) ? b2Service
                    .generatePresignedUrl(article.getLogoFileName()).toString()
                    : b2Service
                            .generatePresignedUrl("libera/default-article.jpg").toString();
        } catch (MalformedURLException | B2Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        return ArticleResponse.builder()
                .id(Base64Converter.numberToBase64(article.getId()))
                .name(article.getName())
                .ref(article.getCategory().getRef())
                .categoryName(article.getCategory().getName())
                .categoryId(Base64Converter.numberToBase64(article.getCategory().getId()))
                .type(article.getType())
                .retention(article.getRetention())
                .retentionPercentage(article.getRetentionPercentage())
                .tax(TaxResponse.builder().id(Base64Converter.numberToBase64(article.getTypeOfTax().getId()))
                        .codigo(article.getTypeOfTax().getCodigo()).mencao(article.getTypeOfTax().getMencao())
                        .norma(article.getTypeOfTax().getNorma())
                        .free(article.getTypeOfTax().isFree())
                        .descricao(article.getTypeOfTax().getDescricao())
                        .rate(article.getTypeOfTax().getRate())
                        .build())
                .price(article.getPrice())
                .description(article.getDescription())
                .barcode(article.getBarcode())
                .logoStatus(article.getLogoStatus())
                .logoUrl(logoUrl)
                .logoExtension(article.getLogoExtension())
                .build();
    }
}
