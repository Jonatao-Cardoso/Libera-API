package com.libera.app.invoice;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.libera.app.invoice.lines.InvoiceLineRequest;
import com.libera.app.invoice.resume.InvoiceResumeRequest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class InvoiceRequest {
    private String invoiceId;
    @NotNull(message = "Nenhum cliente foi selecionado")
    @NotEmpty(message = "Nenhum cliente foi selecionado")
    @NotBlank(message = "Nenhum cliente foi selecionado")
    private String customerId;
    @NotNull(message = "Nenhum caixa/banco foi selecionado")
    @NotEmpty(message = "Nenhum caixa/banco foi selecionado")
    @NotBlank(message = "Nenhum caixa/banco foi selecionado")
    private String bankId;
    @NotNull(message = "Selecione o tipo do documento")
    private InvoiceType invoiceType;
    private LocalDate dueDate;
    private String observation;
    private BigDecimal discountAmount;
    private Double discountPercentage;
    private BigDecimal total;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal retentionAmount;
    private Double retentionPercentage;
    private String externalInvoiceNumber;
    private Boolean isExternal;

    private InvoiceAnulationMotive anulationMotive;
    private String anulationMotiveDescription;

    private Boolean proformaTransformed;
    private Boolean faturaTransformedToRecibo;
    private Boolean faturaTransformedToNota;

    @Valid
    @Size(min = 1, message = "A fatura deve ter pelo menos uma linha")
    private List<InvoiceLineRequest> lines;
    private List<InvoiceResumeRequest> resumes;

}
