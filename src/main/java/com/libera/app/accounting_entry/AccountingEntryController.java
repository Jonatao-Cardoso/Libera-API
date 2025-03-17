package com.libera.app.accounting_entry;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.backblaze.b2.client.exceptions.B2Exception;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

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

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    public void uploadDocument(@RequestParam("document") MultipartFile document,
            @RequestParam("entryId") String entryId, @AuthenticationPrincipal User user)
            throws B2Exception, IOException {
        service.uploadDocument(document, entryId, user);
    }

}
