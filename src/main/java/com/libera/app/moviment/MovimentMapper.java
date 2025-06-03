package com.libera.app.moviment;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.Util;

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
                .bankNameAndNumber(moviment.getBank().getBankAcronym().equals("CASH") ? Util.getBancoNome("CASH")
                        : Util.getBancoNome(moviment.getBank().getBankAcronym()) + " - " + moviment.getBank().getNumber())
                .documentType(moviment.getDocumentType())
                .documentTypeName(moviment.getDocumentType().equals(DocumentType.ACCOUNT_PAYABLE) ? "Conta a pagar" : moviment.getDocumentType().equals(DocumentType.EXPENSE) ? "Despesa" : moviment.getDocumentType().equals(DocumentType.FATURA_RECIBO) ? "Factura Recibo" : moviment.getDocumentType().equals(DocumentType.NOTA_CREDITO) ? "Nota de Crédito" : moviment.getDocumentType().equals(DocumentType.RECIBO) ? "Recibo" : moviment.getDocumentType().equals(DocumentType.REVENUE) ? "Receita" : moviment.getDocumentType().equals(DocumentType.SALDO_INICIAL) ? "Saldo Inicial" : "Transferência")
                .date(moviment.getMovimentDate() != null ? moviment.getMovimentDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : moviment.getDataCriacao()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }
}