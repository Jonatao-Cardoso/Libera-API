package com.libera.app.conta;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/contas")
@Tag(name = "Conta")
@RequiredArgsConstructor
public class ContaController {
    private final ContaService contaService;

    @GetMapping
    public ResponseEntity<List<ContaResponse>> buscarTodasContasPeloIdDaClasse(@RequestParam("classeId") String classeId) {
        return ResponseEntity.ok(contaService.buscarTodasContasPeloIdDaClasse(classeId));
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public void salvarConta(@Valid @RequestBody ContaRequest contaRequest, @AuthenticationPrincipal User user) {
        contaService.salvarConta(contaRequest, user);
    }

}
