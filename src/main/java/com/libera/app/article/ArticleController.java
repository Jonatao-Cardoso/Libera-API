package com.libera.app.article;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/articles")
@RequiredArgsConstructor
@Tag(name = "Artigos", description = "API para gestão dos artigos")
public class ArticleController {

    private final ArticleService service;

    @PostMapping
    public ResponseEntity<String> createArticle(@RequestBody @Valid ArticleRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.createArticle(request, user));
    }

    @PutMapping("/{articleId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateArticle (@PathVariable("articleId") String articleId, @RequestBody @Valid ArticleRequest request,
            @AuthenticationPrincipal User user) {
       service.updateArticle(articleId, request, user);
    }

    @PostMapping("/picture/{articleId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void updateArticlePicture(@RequestParam("picture") MultipartFile file,
            @PathVariable("articleId") String articleId, @AuthenticationPrincipal User user)
            throws B2Exception, IOException {
        service.updateArticlePicture(file, articleId, user.getCustomerCompany());
    }

    @GetMapping("/{articleId}")
    public ResponseEntity<ArticleResponse> getArticle(@PathVariable("articleId") String articleId) {
        return ResponseEntity.ok(service.getArticle(articleId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<ArticleResponse>> getAllArticles(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAllArticles(user.getCustomerCompany()));
    }

    @GetMapping("/all/search")
    public ResponseEntity<List<ArticleResponse>> getAllArticlesSearching(@AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "%%", value = "search") String search) {
        return ResponseEntity.ok(service.getAllArticlesSearching(user.getCustomerCompany(), search));
    }

    @GetMapping("/all/category/{categoryId}")
    public ResponseEntity<List<ArticleResponse>> getAllArticlesByCategory(@AuthenticationPrincipal User user,
            @PathVariable("categoryId") String categoryId) {
        return ResponseEntity.ok(service.getAllArticlesByCategory(user.getCustomerCompany(), categoryId));
    }

}
