package com.libera.app.classe;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/classes")
@Tag(name = "Classe")
public class ClasseController {
    private final ClasseService classeService;

    @GetMapping
    public ResponseEntity <List<ClasseResponse>> buscarTodasAsClasses () {
        return ResponseEntity.ok(classeService.buscarTodasAsClasses());
    }
}
