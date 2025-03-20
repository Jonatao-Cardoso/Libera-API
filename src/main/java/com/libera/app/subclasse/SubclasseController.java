package com.libera.app.subclasse;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/subclasses")
@Tag(name = "Subclasse")
public class SubclasseController {

    private final SubclasseService service;

    @GetMapping("/classes")
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclassesPelaClasseId(
            @RequestParam(defaultValue = "0", name = "classeId", required = false) Long classeId) {
        return ResponseEntity.ok(service.buscarTodasSubclassesPelaClasseId(classeId));
    }

    @GetMapping("/classes/busca")
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(
            @RequestParam(defaultValue = "0", name = "classeId", required = false) Long classeId,
            @RequestParam(defaultValue = "", name = "busca", required = false) String busca) {
        return ResponseEntity
                .ok(service.buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(classeId, busca));
    }

    @GetMapping
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclasses() {
        return ResponseEntity.ok(service.buscarTodasSubclasses());
    }

    @GetMapping("/busca")
    public ResponseEntity<List<SubclasseResponse>> buscarTodasSubclassesMaisNomeECodigoDeConta(
            @RequestParam(defaultValue = "", name = "busca", required = false) String busca) {
        return ResponseEntity
                .ok(service.buscarTodasSubclassesMaisNomeECodigoDeConta(busca));
    }

    @GetMapping("/codigo")
    public ResponseEntity<SubclasseResponse> buscarTodasSubclassesPeloCodigo(
            @RequestParam(name = "codigo", required = true) String codigo) {
        return ResponseEntity.ok(service.buscarTodasSubclassesPeloCodigo(codigo));
    }

}
