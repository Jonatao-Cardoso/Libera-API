package com.libera.app.invoice;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class InvoiceReceiptRequest {
    private Boolean retention;
    @NotNull(message = "Informe a data de pagamento")
    private LocalDate paymentDate;
    @NotNull(message = "Não foi informado o identificador da FATURA")
    @NotEmpty(message = "Não foi informado o identificador da FATURA")
    @NotBlank(message = "Não foi informado o identificador da FATURA")
    private String invoiceId;
}
