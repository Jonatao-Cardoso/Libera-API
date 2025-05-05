package com.libera.app.invoice;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
            @AuthenticationPrincipal User user) throws Exception {
        return ResponseEntity.ok(service.createInvoice(request, user));
    }

    @PostMapping("/receipt")
    public ResponseEntity<String> createReceipt(@RequestBody @Valid InvoiceReceiptRequest request,
            @AuthenticationPrincipal User user) throws Exception {
        return ResponseEntity.ok(service.createReceipt(request, user));
    }

    @PostMapping("/fatura")
    public ResponseEntity<String> createFatura(@RequestBody @Valid InvoiceRequest request,
            @AuthenticationPrincipal User user) throws Exception {
        return ResponseEntity.ok(service.createFatura(request, user));
    }

    @PostMapping("/credit-note")
    public ResponseEntity<String> createCreditNote(@RequestBody @Valid InvoiceRequest request,
            @AuthenticationPrincipal User user) throws Exception {
        return ResponseEntity.ok(service.createCreditNote(request, user));
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable("invoiceId") String invoiceId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getInvoice(invoiceId, user));
    }

    @GetMapping("/download/{invoiceId}")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable("invoiceId") String invoiceId,
            @AuthenticationPrincipal User user) throws Exception {
        var invoice = service.getInvoice(invoiceId, user);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + invoice.getInvoiceNumber() + ".pdf")
                .body(service.downloadInvoice(invoice, user.getCustomerCompany()));
    }

    @GetMapping("/all")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByType(@RequestParam("invoiceType") InvoiceType invoiceType,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getInvoicesByType(invoiceType, user));
    }

    @GetMapping("/all/search")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByTypeAndSearch(
            @RequestParam("invoiceType") InvoiceType invoiceType,
            @RequestParam(defaultValue = "%%", name = "search") String search,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getInvoicesByTypeAndSearch(invoiceType, search, user));
    }

}
