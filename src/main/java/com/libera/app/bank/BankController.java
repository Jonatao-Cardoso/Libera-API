package com.libera.app.bank;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@Tag(name = "Bank", description = "Bank API")
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/banks")
public class BankController {

    private final BankService bankService;

    @PostMapping
    public ResponseEntity<String> createAccount(@RequestBody @Valid BankRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bankService.createAccount(request, user));
    }

    @GetMapping
    public ResponseEntity<List<BankResponse>> getAccounts(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(bankService.getAccounts(user));
    }

    @GetMapping("/bank-only")
    public ResponseEntity<List<BankResponse>> getAccountsBankOnly(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(bankService.getAccountsBankOnly(user));
    }

    @GetMapping("/{bankId}")
    public ResponseEntity<BankResponse> getAccount(@PathVariable("bankId") String bankId) {
        return ResponseEntity.ok(bankService.getAccount(bankId));
    }

    @PutMapping("/{bankId}")
    @ResponseStatus(HttpStatus.OK)
    public void updateAccount(@PathVariable("bankId") String bankId,
            @RequestBody @Valid BankRequest request) {
        bankService.updateAccount(bankId, request);
    }

    @DeleteMapping("/{bankId}")
    @ResponseStatus(HttpStatus.OK)
    public void deleteAccount(@PathVariable("bankId") String bankId) {
        bankService.deleteAccount(bankId);
    }

    @GetMapping("/all/{companyId}")
    public ResponseEntity<List<BankResponse>> getAccountsByCompany(
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(bankService.getAccountsByCompany(companyId));
    }
}
