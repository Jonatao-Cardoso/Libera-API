package com.libera.app.moviment;

import java.time.LocalDate;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.libera.app.user.User;

import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JRException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/libera/moviments")
public class MovimentController {

    private final MovimentService movimentService;

    @GetMapping
    public ResponseEntity<?> allMovimentsByCompany(@AuthenticationPrincipal User user,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompany(user);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompany(user));
    }

    @GetMapping("/date-interval")
    public ResponseEntity<?> allMovimentsByCompanyAndDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @AuthenticationPrincipal User user) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyAndDateInterval(start, end, user);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyAndDateInterval(start, end, user));
    }

    @GetMapping("/bank/date-interval")
    public ResponseEntity<?> allMovimentsByCompanyAndDateIntervalAndBank(
            @RequestParam("bankId") String bankId,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @AuthenticationPrincipal User user) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyAndDateIntervalAndBank(bankId, start, end,
                    user);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyAndDateIntervalAndBank(bankId, start, end, user));
    }

    @GetMapping("/bank")
    public ResponseEntity<?> allMovimentsByCompanyAndBank(
            @RequestParam("bankId") String bankId,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @AuthenticationPrincipal User user) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyAndBank(bankId, user);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyAndBank(bankId, user));
    }

    @GetMapping("/{companyId}")
    public ResponseEntity<?> allMovimentsByCompanyId(@PathVariable("companyId") String companyId,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyId(companyId);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyId(companyId));
    }

    @GetMapping("/{companyId}/date-interval")
    public ResponseEntity<?> allMovimentsByCompanyIdAndDateInterval(
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @PathVariable("companyId") String companyId) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyIdAndDateInterval(start, end, companyId);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyIdAndDateInterval(start, end, companyId));
    }

    @GetMapping("/{companyId}/bank/date-interval")
    public ResponseEntity<?> allMovimentsByCompanyIdAndDateIntervalAndBank(
            @RequestParam("bankId") String bankId,
            @RequestParam("start") LocalDate start, @RequestParam("end") LocalDate end,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @PathVariable("companyId") String companyId) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyIdAndDateIntervalAndBank(bankId, start, end,
                    companyId);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity
                .ok(movimentService.allMovimentsByCompanyIdAndDateIntervalAndBank(bankId, start, end, companyId));
    }

    @GetMapping("/{companyId}/bank")
    public ResponseEntity<?> allMovimentsByCompanyIdAndBank(
            @RequestParam("bankId") String bankId,
            @RequestParam(required = true, defaultValue = "false", value = "export") Boolean export,
            @PathVariable("companyId") String companyId) throws JRException {
        if (export) {
            var movimentsResponse = movimentService.allMovimentsByCompanyIdAndBank(bankId, companyId);
            byte[] exportData = movimentService.exportMoviments(movimentsResponse);

            // Configurar os headers da resposta HTTP
            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Disposition",
                    "inline; filename=Movimentos.xlsx");
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .headers(headers)
                    .body(exportData);
        }
        // Se não for para exportar, retorna a lista normalmente
        return ResponseEntity.ok(movimentService.allMovimentsByCompanyIdAndBank(bankId, companyId));
    }

}
