package com.libera.app.accounting_entry;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;
import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistoryRequest;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/api/v1/libera/accounting-entries")
@RequiredArgsConstructor
@Tag(name = "Lançamentos Contábeis", description = "API para gestão dos lançamentos contábeis")
public class AccountingEntryController {

    private final AccountingEntryService service;

    @PostMapping
    public ResponseEntity<String> createAccountingEntry(@RequestBody @Valid AccountingEntryRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.createAccountingEntry(request, user));
    }

    @PostMapping("/{entryId}/account-payable/history")
    @ResponseStatus(value = HttpStatus.OK)
    public void createAccountPayableHistory(@RequestBody @Valid AccountPayableHistoryRequest request,
            @PathVariable("entryId") String entryId,
            @AuthenticationPrincipal User user) {
        service.createAccountPayableHistory(request, entryId, user);
    }

    @PutMapping("/update/{entryId}")
    @ResponseStatus(HttpStatus.OK)
    public void updateAccountingEntry(@RequestBody @Valid AccountingEntryRequest request,
            @PathVariable("entryId") String entryId, @AuthenticationPrincipal User user) {
        service.updateAccountingEntry(request, entryId, user);
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocument(@RequestParam("document") MultipartFile document,
            @RequestParam("entryId") String entryId, @AuthenticationPrincipal User user)
            throws B2Exception, IOException {
        service.uploadDocument(document, entryId, user);
    }

    @GetMapping
    public ResponseEntity<List<AccountingEntryResponse>> getAccountingEntries(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAccountingEntries(user));
    }

    @GetMapping("/{entryId}")
    public ResponseEntity<AccountingEntryResponse> getOneEntry(@AuthenticationPrincipal User user,
            @PathVariable("entryId") String entryId) {
        return ResponseEntity.ok(service.getOneEntry(user, entryId));
    }

    @GetMapping("/admin/{entryId}")
    public ResponseEntity<AccountingEntryResponse> getOneEntryAdmin (@RequestParam("companyId") String companyId,
            @PathVariable("entryId") String entryId) {
        return ResponseEntity.ok(service.getOneEntryAdmin(companyId, entryId));
    }

    @GetMapping("/type")
    public ResponseEntity<?> getAccountingEntriesByType(@AuthenticationPrincipal User user,
            @RequestParam("type") MovimentType type,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export)
            throws JRException {
        if (export) {
            var entriesResponse = service.getAccountingEntriesByType(user, type);
            byte[] exportData = service.exportAccountingEntries(entriesResponse, type);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Lançamentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(service.getAccountingEntriesByType(user, type));
    }

    @GetMapping("/date-interval")
    public ResponseEntity<List<AccountingEntryResponse>> getAccountingEntriesByDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(service.getAccountingEntriesByDateInterval(start, end, user));
    }

    @GetMapping("/type/date-interval")
    public ResponseEntity<?> getAccountingEntriesByTypeAndDateInterval(
            @RequestParam("type") MovimentType type,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @AuthenticationPrincipal User user) throws JRException {
        if (export) {
            var entriesResponse = service.getAccountingEntriesByTypeAndDateInterval(start, end, type, user);
            byte[] exportData = service.exportAccountingEntries(entriesResponse, type);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Lançamentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(service.getAccountingEntriesByTypeAndDateInterval(start, end, type, user));
    }

    @GetMapping("/type/status")
    public ResponseEntity<?> getAccountingEntriesByTypeAndStatus(
            @RequestParam("type") MovimentType type,
            @RequestParam("status") AccountPayableStatus status,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @AuthenticationPrincipal User user) throws JRException {
        if (export) {
            var entriesResponse = service.getAccountingEntriesByTypeAndStatus(status, type, user);
            byte[] exportData = service.exportAccountingEntries(entriesResponse, type);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Lançamentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(service.getAccountingEntriesByTypeAndStatus(status, type, user));
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<AccountingEntryResponse>> getAccountingEntriesByCompanyId(
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getAccountingEntriesByCompanyId(companyId));
    }

    @GetMapping("/company/{companyId}/type")
    public ResponseEntity<?> getAccountingEntriesByCompanyIdByType(
            @PathVariable("companyId") String companyId,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @RequestParam("type") MovimentType type) throws JRException {
        if (export) {
            var entriesResponse = service.getAccountingEntriesByCompanyIdByType(companyId, type);
            byte[] exportData = service.exportAccountingEntries(entriesResponse, type);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Lançamentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(service.getAccountingEntriesByCompanyIdByType(companyId, type));
    }

    @GetMapping("/company/{companyId}/date-interval")
    public ResponseEntity<List<AccountingEntryResponse>> getAccountingEntriesByCompanyIdByDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(service.getAccountingEntriesByCompanyIdByDateInterval(start, end, companyId));
    }

    @GetMapping("/company/{companyId}/type/date-interval")
    public ResponseEntity<?> getAccountingEntriesByCompanyIdByTypeAndDateInterval(
            @RequestParam("type") MovimentType type,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @PathVariable("companyId") String companyId) throws JRException {
                if (export) {
                    var entriesResponse = service.getAccountingEntriesByCompanyIdByTypeAndDateInterval(start, end, type, companyId);
                    byte[] exportData = service.exportAccountingEntries(entriesResponse, type);
        
                    // Configurar os headers da resposta HTTP
                    HttpHeaders headers = new HttpHeaders();
                    headers.add("Content-Disposition",
                            "inline; filename=Lançamentos.xlsx");
                    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        
                    return ResponseEntity
                            .status(HttpStatus.OK)
                            .headers(headers)
                            .body(exportData);
                }
        return ResponseEntity
                .ok(service.getAccountingEntriesByCompanyIdByTypeAndDateInterval(start, end, type, companyId));
    }

    @GetMapping("/download/attachment/{entryId}")
    public ResponseEntity<byte[]> downloadPaymentProve(@PathVariable("entryId") String entryId)
            throws IOException, B2Exception {
        var entry = service.getAccountingEntryEntity(entryId);
        byte[] attachment = service.downloadAttachment(entry.getAttachmentFileKey());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=" + entry.getFileName())
                .body(attachment);

    }

    @DeleteMapping("/{entryId}")
    @ResponseStatus(value = HttpStatus.OK)
    public void deleteAccountingEntry(@PathVariable("entryId") String entryId) {
        service.deleteAccountingEntry(entryId);
    }

}
