package com.libera.app.conta;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/contas")
@Tag(name = "Conta")
@RequiredArgsConstructor
public class ContaController {
    private final ContaService contaService;

    @GetMapping
    public ResponseEntity<List<ContaResponse>> buscarTodasContasPeloIdDaClasse(@RequestParam("classeId") String classeId) {
        return ResponseEntity.ok(contaService.buscarTobuscarTodasContasPeloIdDaClassedasContas(classeId));
    }

    /*@GetMapping("/buscar")
    public ResponseEntity<List<ContaResponse>> buscarTodasContasPeloNomeOuCodigo(
            @RequestParam(defaultValue = "%%", name = "buscarPeloNomeOuCodigo", required = false) String buscarPeloNomeOuCodigo) {
        return ResponseEntity.ok(contaService
                .buscarTodasContasPeloNomeOuCodigo(buscarPeloNomeOuCodigo));
    }

    @GetMapping("/{contaId}")
    public ResponseEntity<ContaResponse> buscarPeloId(@PathVariable("contaId") String contaIdBase64) {
        return ResponseEntity.ok(contaService.buscarPeloId(Base64Converter.base64ToNumber(contaIdBase64)));
    }

    @GetMapping("/codigo/{codigoConta}")
    public ResponseEntity<ContaResponse> buscarPeloCodigoDaConta(@PathVariable("codigoConta") String codigoConta) {
        return ResponseEntity.ok(contaService.buscarPeloCodigoDaConta(codigoConta));
    }

    @GetMapping("/codigo/lancamento/{codigoConta}")
    public ResponseEntity<ContaResponse> buscarPeloCodigoDaContaEEmpresa(
            @PathVariable("codigoConta") String codigoConta,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(contaService.buscarPeloCodigoDaConta(codigoConta));
    }*/

}
