package com.libera.app.dashboard;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.accounting_entry.AccountingEntryService;
import com.libera.app.invoice.InvoiceService;
import com.libera.app.moviment.MonthlyMovimentSummary;
import com.libera.app.moviment.MovimentService;
import com.libera.app.user.User;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/libera/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard")
public class DashboardController {

    private final AccountingEntryService accountingEntryService;
    private final MovimentService movimentService;
    private final InvoiceService invoiceService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardResponse> getDashboardData(@AuthenticationPrincipal User user) {
        var totalReceivables = accountingEntryService.getTotalReceita(user).add(invoiceService.getTotalInvoices(user));
        var totalExpenses = accountingEntryService.getTotalDespesa(user);
        var totalTaxesToPay = invoiceService.getTotalTaxes(user).add(accountingEntryService.getTotalRetention(user));

        return ResponseEntity.ok(DashboardResponse.builder()
                .totalReceivables(totalReceivables)
                .totalPayables(totalExpenses)
                .taxesToPay(totalTaxesToPay)
                .build());
    }

    @GetMapping("/moviments")
    public ResponseEntity<List<MonthlyMovimentSummary>> getDashboardMovimentData(@AuthenticationPrincipal User user) {
       return ResponseEntity.ok(movimentService.getMonthlyMovimentSummary(user));
    }

}
