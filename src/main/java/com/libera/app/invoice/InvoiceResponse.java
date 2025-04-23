package com.libera.app.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.libera.app.bank.BankResponse;
import com.libera.app.customer.customer.CustomerResponse;
import com.libera.app.invoice.lines.InvoiceLineResponse;
import com.libera.app.invoice.resume.InvoiceResumeResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class InvoiceResponse {
    private String id;
    private String invoiceNumber;
    private String observation;
    private String hashMsg;
    private String externalInvoiceNumber;
    private Boolean isExternal;
    private Boolean proformaTransformed;
    private Boolean faturaTransformedToRecibo;
    private Boolean faturaTransformedToNota;
    private Boolean faturaReciboTransformedToNota;
    private Boolean retention;
    private int number;
    private int year;
    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private String userWhoCreated;
    private InvoiceType invoiceType;
    private BigDecimal total;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal discountAmount;
    private BigDecimal retentionAmount;
    private Double discountPercentage;
    private Double retentionPercentage;

    private InvoiceAnulationMotive anulationMotive;
    private String anulationMotiveDescription;

    private BankResponse bank;
    private CustomerResponse customer;
    private List<InvoiceLineResponse> lines;
    private List<InvoiceResumeResponse> resumes;

    private InvoiceResponse parentInvoice;

}
