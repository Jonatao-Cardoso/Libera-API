package com.libera.app.invoice;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/invoices")
@RequiredArgsConstructor
@Tag(name = "Faturação", description = "API para gerir os documentos de faturação")
public class InvoiceController {

    private final InvoiceService service;

    @GetMapping("/invoice-number")
    public ResponseEntity<String> getNextInvoiceNumber(@RequestParam("invoiceType") InvoiceType invoiceType,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getNextInvoiceNumber(invoiceType, user));
    }

    @PostMapping
    public ResponseEntity<String> createInvoice(@RequestBody @Valid InvoiceRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.createInvoice(request, user));
    }

}
