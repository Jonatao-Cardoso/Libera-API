package com.libera.app.invoice;

import java.time.LocalDate;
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

import com.libera.app.customer.company.CustomerCompanyMapper;
import com.libera.app.customer.company.CustomerCompanyService;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/invoices")
@RequiredArgsConstructor
@Tag(name = "Faturação", description = "API para gerir os documentos de faturação")
public class InvoiceController {

    private final InvoiceService service;
    private final CustomerCompanyService customerCompanyService;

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

    @GetMapping("/admin/{invoiceId}")
    public ResponseEntity<InvoiceResponse> getInvoiceAdmin(@PathVariable("invoiceId") String invoiceId,
            @RequestParam("companyId") String companyId) {
        return ResponseEntity.ok(service.getInvoiceAdmin(invoiceId, companyId));
    }

    @GetMapping("/download/{invoiceId}")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable("invoiceId") String invoiceId,
            @AuthenticationPrincipal User user) throws Exception {
        var invoice = service.getInvoice(invoiceId, user);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + invoice.getInvoiceNumber() + ".pdf")
                .body(service.downloadInvoice(invoice, user.getCustomerCompany()));
    }

     @GetMapping("/admin/download/{invoiceId}")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable("invoiceId") String invoiceId,
            @RequestParam("companyId") String companyId) throws Exception {
        var invoice = service.getInvoiceAdmin(invoiceId, companyId);
        var company = customerCompanyService.getCustomerCompanyByIdEntity(companyId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + invoice.getInvoiceNumber() + ".pdf")
                .body(service.downloadInvoice(invoice, company));
    }

    @GetMapping("/all")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByType(@RequestParam("invoiceType") InvoiceType invoiceType,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getInvoicesByType(invoiceType, user));
    }

    @GetMapping("/company/all")
    public ResponseEntity<List<InvoiceResponse>> getCompanyInvoicesByType(
            @RequestParam("invoiceType") InvoiceType invoiceType,
            @RequestParam("companyId") String companyId) {
        return ResponseEntity.ok(service.getCompanyInvoicesByType(invoiceType, companyId));
    }

    @GetMapping("/all/search")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByTypeAndSearch(
            @RequestParam("invoiceType") InvoiceType invoiceType,
            @RequestParam(defaultValue = "%%", name = "search") String search,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getInvoicesByTypeAndSearch(invoiceType, search, user));
    }

    @GetMapping("/company/all/search")
    public ResponseEntity<List<InvoiceResponse>> getCompanyInvoicesByTypeAndSearch(
            @RequestParam("invoiceType") InvoiceType invoiceType,
            @RequestParam(defaultValue = "%%", name = "search") String search,
            @RequestParam("companyId") String companyId) {
        return ResponseEntity.ok(service.getCompanyInvoicesByTypeAndSearch(invoiceType, search, companyId));
    }

    @GetMapping("/all/date-interval")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByTypeAndDateInterval(
            @RequestParam("invoiceType") InvoiceType invoiceType,
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getInvoicesByTypeAndDateInterval(invoiceType, startDate, endDate, user));
    }

    @GetMapping("/company/all/date-interval")
    public ResponseEntity<List<InvoiceResponse>> getCompanyInvoicesByTypeAndDateInterval(
            @RequestParam("invoiceType") InvoiceType invoiceType,
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate,
            @RequestParam("companyId") String companyId) {
        return ResponseEntity
                .ok(service.getCompanyInvoicesByTypeAndDateInterval(invoiceType, startDate, endDate, companyId));
    }

}
