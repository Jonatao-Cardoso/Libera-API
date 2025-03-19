package com.libera.app.tax;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/taxes")
@RequiredArgsConstructor
@Tag(name = "Impostos", description = "API para gerir os impostos")
public class TaxController {

    private final TaxService service;

    @GetMapping
    public ResponseEntity<List<TaxResponse>> findAllTaxes() {
        return ResponseEntity.ok(service.findAllTaxes());
    }

}
