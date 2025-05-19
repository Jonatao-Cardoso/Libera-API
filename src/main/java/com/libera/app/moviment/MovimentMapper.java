package com.libera.app.moviment;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;

@Service
public class MovimentMapper {

    public MovimentResponse toResponse(Moviment moviment, BigDecimal saldo) {
        return MovimentResponse.builder()
                .id(Base64Converter.numberToBase64(moviment.getId()))
                .description(moviment.getDescription())
                .entrada(moviment.getEntrada())
                .saida(moviment.getSaida())
                .saldo(saldo)
                .isInvoiceOrNot(moviment.getInvoice() != null)
                .invoiceId(moviment.getInvoice() != null ? Base64Converter.numberToBase64(moviment.getInvoice().getId())
                        : null)
                .entryId(moviment.getAccountingEntry() != null
                        ? Base64Converter.numberToBase64(moviment.getAccountingEntry().getId())
                        : null)
                .invoiceNumber(moviment.getInvoice() != null ? moviment.getInvoice().getInvoiceNumber()
                        : null)
                .entryFilename(moviment.getAccountingEntry() != null
                        ? moviment.getAccountingEntry().getFileName()
                        : null)
                .documentType(moviment.getDocumentType())
                .date(moviment.getMovimentDate() != null ? moviment.getMovimentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : moviment.getDataCriacao()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }
}