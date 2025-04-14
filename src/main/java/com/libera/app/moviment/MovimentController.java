package com.libera.app.moviment;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/moviments")
public class MovimentController {

    private final MovimentService movimentService;

    @GetMapping
    public ResponseEntity<MovimentDTO> allMovimentsByCompany(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompany(user));
    }

    @GetMapping("/date-interval")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyAndDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyAndDateInterval(start, end, user));
    }

    @GetMapping("/bank/date-interval")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyAndDateIntervalAndBank(
            @RequestParam("bankId") String bankId,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyAndDateIntervalAndBank(bankId, start, end, user));
    }

    @GetMapping("/bank")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyAndBank(
            @RequestParam("bankId") String bankId, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyAndBank(bankId, user));
    }

    @GetMapping("/{companyId}")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyId(@PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyId(companyId));
    }

    @GetMapping("/{companyId}/date-interval")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyIdAndDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyIdAndDateInterval(start, end, companyId));
    }

    @GetMapping("/{companyId}/bank/date-interval")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyIdAndDateIntervalAndBank(
            @RequestParam("bankId") String bankId,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @PathVariable("companyId") String companyId) {
        return ResponseEntity
                .ok(movimentService.allMovimentsByCompanyIdAndDateIntervalAndBank(bankId, start, end, companyId));
    }

    @GetMapping("/{companyId}/bank")
    public ResponseEntity<MovimentDTO> allMovimentsByCompanyIdAndBank(
            @RequestParam("bankId") String bankId, @PathVariable("companyId") String companyId) {
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyIdAndBank(bankId, companyId));
    }

}
