package com.libera.app.invoice.lines;

import org.springframework.stereotype.Service;

import com.libera.app.article.ArticleMapper;
import com.libera.app.article.ArticleRepository;
import com.libera.app.invoice.Invoice;
import com.libera.app.services.B2Service;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceLineMapper {

    private final ArticleRepository articleRepository;

    public InvoiceLine toEntity(InvoiceLineRequest request, Invoice invoice) {
        var article = articleRepository.findById(Base64Converter.base64ToNumber(request.getArticleId()))
                .orElseThrow(() -> new IllegalArgumentException("Artigo não encontrado"));

        return InvoiceLine.builder()
                .description(request.getDescription())
                .value(request.getPrice())
                .value_total(request.getTotal())
                .quantity(request.getQuantity())
                .iva_percentage(request.getIvaPercentage())
                .retention(request.getRetention())
                .ivaIncluded(request.getIva())
                .retention_percentage(request.getRetentionPercentage())
                .discount_percentage(request.getDiscountPercentage())
                .motive_exclusion(request.getMotiveExclusion())
                .article(article)
                .invoice(invoice)
                .build();
    }

    public InvoiceLineResponse toResponse(InvoiceLine entity, ArticleMapper mapper, B2Service b2Service) {
        return InvoiceLineResponse.builder()
                .id(Base64Converter.numberToBase64(entity.getId()))
                .description(entity.getDescription())
                .price(entity.getValue())
                .total(entity.getValue_total())
                .quantity(entity.getQuantity())
                .iva(entity.getIvaIncluded())
                .ivaPercentage(entity.getIva_percentage())
                .retention(entity.getRetention())
                .categoryRef(entity.getArticle().getCategory().getRef())
                .retentionPercentage(entity.getRetention_percentage())
                .discountPercentage(entity.getDiscount_percentage())
                .motiveExclusion(entity.getMotive_exclusion())
                .article(mapper.mapToResponse(entity.getArticle(), b2Service))
                .build();
    }

}
