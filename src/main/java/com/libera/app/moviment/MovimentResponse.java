package com.libera.app.moviment;

import java.math.BigDecimal;

import com.libera.app.accounting_entry.AccountingEntryResponse;
import com.libera.app.invoice.InvoiceResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MovimentResponse {
    private String id;
    private String description;
    private BigDecimal entrada;
    private BigDecimal saida;
    private BigDecimal saldo;
    private DocumentType documentType;
    private String documentTypeName;
    private Boolean isInvoiceOrNot;
    private String invoiceId;
    private String invoiceNumber;
    private String entryId; 
    private String entryFilename;
    private String date;
    private String bankNameAndNumber;
}
