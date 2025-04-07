package com.libera.app.article;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
