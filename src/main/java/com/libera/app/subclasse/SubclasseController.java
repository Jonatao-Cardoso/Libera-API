package com.libera.app.subclasse;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/subclasses")
@Tag(name = "Subclasse")
public class SubclasseController {

    private final SubclasseService service;

    @GetMapping
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclasses(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.buscarTodasSubclasses(user));
    }

    @GetMapping("/one/{subclasseId}")
    public ResponseEntity<SubclasseResponse> buscarSubclasse( @PathVariable("subclasseId") String subclasseId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.buscarSubclasse(subclasseId, user));
    }

    @GetMapping("/busca")
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclassesMaisNomeECodigoDeConta(
            @RequestParam(defaultValue = "", name = "busca", required = false) String busca,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.buscarTodasSubclassesMaisNomeECodigoDeConta(busca, user));
    }

    @GetMapping("/classes")
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclassesPelaClasseId(
            @RequestParam(defaultValue = "0", name = "classeId", required = false) String classeId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.buscarTodasSubclassesPelaClasseId(classeId, user));
    }

    @GetMapping("/classes/busca")
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(
            @RequestParam(defaultValue = "0", name = "classeId", required = false) String classeId,
            @RequestParam(defaultValue = "", name = "busca", required = false) String busca,
            @AuthenticationPrincipal User user) {
        return ResponseEntity
                .ok(service.buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(classeId, busca,
                        user));
    }

}
