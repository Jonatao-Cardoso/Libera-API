package com.libera.app.article;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.category.CategoryRepository;
import com.libera.app.conta.ContaRequest;
import com.libera.app.conta.ContaService;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.exceptions.OperationNotPermittedException;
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
    private final ContaService conta;

    @Value("${application.data-storage}")
    private String storagePath;

    @Transactional
    public String createArticle(ArticleRequest request, User user) {
        var tax = taxRepository.findById(Base64Converter.base64ToNumber(request.getTaxId()))
                .orElseThrow(() -> new EntityNotFoundException("Imposto não encontrado"));

        var category = categoryRepository.findById(Base64Converter.base64ToNumber(request.getCategoryId()))
                .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada"));

        var article = mapper.mapToEntity(request, tax, user.getCustomerCompany(), category);

        if (article.getType() == ArticleType.PRODUCT) {
            ContaRequest contaRequest = new ContaRequest();
            contaRequest.setCodigo("1.1");
            contaRequest.setNome(article.getName());
            conta.salvarConta(contaRequest, user);
        } else {
            ContaRequest contaRequest = new ContaRequest();
            contaRequest.setCodigo("1.2");
            contaRequest.setNome(article.getName());
            conta.salvarConta(contaRequest, user);

        }

        return Base64Converter.numberToBase64(repository.save(article).getId());
    }

    @Transactional
    public void updateArticle(String articleId, ArticleRequest request, User user) {

        var article = repository.findById(Base64Converter.base64ToNumber(articleId))
                .orElseThrow(() -> new EntityNotFoundException("Artigo não encontrado"));

        var tax = taxRepository.findById(Base64Converter.base64ToNumber(request.getTaxId()))
                .orElseThrow(() -> new EntityNotFoundException("Imposto não encontrado"));

        var category = categoryRepository.findById(Base64Converter.base64ToNumber(request.getCategoryId()))
                .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada"));

        mapper.updateEntity(article, request, tax, category);

        repository.save(article);

    }

    @Transactional
    public void updateArticlePicture(MultipartFile file, String articleId, CustomerCompany customerCompany)
            throws IOException {

        var article = repository.findById(Base64Converter.base64ToNumber(articleId))
                .orElseThrow(() -> new EntityNotFoundException("Artigo não encontrado"));

        if (file == null || file.isEmpty()) {
            throw new OperationNotPermittedException(
                    "Selecione uma imagem para o artigo");
        }

        String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.'));

        Files.createDirectories(
                Paths.get(storagePath + "/empresas/emp"
                        + (customerCompany.getId() < 10 ? "0" + customerCompany.getId() : customerCompany.getId())
                        + "/articles/art" + (article.getId() < 10 ? "0" + article.getId() : article.getId())));

        String fileKey = storagePath + "/empresas/emp"
                + (customerCompany.getId() < 10 ? "0" + customerCompany.getId() : customerCompany.getId())
                + "/articles/art" + (article.getId() < 10 ? "0" + article.getId() : article.getId()) + "/"
                + file.getOriginalFilename();

        try {
            if (article.getLogoStatus().equals(LogoStatus.CUSTOM)) {
                Files.deleteIfExists(Paths.get(article.getLogoFileName()));
            }

            Files.write(Paths.get(fileKey), file.getBytes());

            article.setLogoStatus(LogoStatus.CUSTOM);
            article.setLogoFileName(fileKey);
            article.setLogoExtension(extension);

        } catch (IOException e) {
            e.printStackTrace();
            throw new OperationNotPermittedException("Erro ao atualizar a imagem do artigo");
        }

        repository.save(article);
    }

    public ArticleResponse getArticle(String articleId) {
        var article = repository.findById(Base64Converter.base64ToNumber(articleId))
                .orElseThrow(() -> new EntityNotFoundException("Artigo não encontrado"));

        return mapper.mapToResponse(article);
    }

    public List<ArticleResponse> getAllArticles(CustomerCompany customerCompany) {
        var articles = repository.findAllByCustomerCompanyId(customerCompany.getId());

        return articles.stream().map(article -> mapper.mapToResponse(article)).toList();
    }

    public List<ArticleResponse> getAllArticlesSearching(CustomerCompany customerCompany, String search) {
        var articles = repository.findAllByCustomerCompanyIdAndName(customerCompany.getId(), "%" + search + "%");

        return articles.stream().map(article -> mapper.mapToResponse(article)).toList();
    }

    public List<ArticleResponse> getAllArticlesByCategory(CustomerCompany customerCompany, String categoryId) {
        var articles = repository.findAllByCustomerCompanyIdAndCategoryId(customerCompany.getId(),
                Base64Converter.base64ToNumber(categoryId));

        return articles.stream().map(article -> mapper.mapToResponse(article)).toList();
    }
}
