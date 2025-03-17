package com.libera.app.accounting_entry.transference;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TransferenceRequest {
    @NotNull(message = "Selecione o banco de origem")
    @NotEmpty(message = "Selecione o banco de origem")
    @NotBlank(message = "Selecione o banco de origem")
    private String originBankId;
    @NotNull(message = "Selecione o banco de destino")
    @NotEmpty(message = "Selecione o banco de destino")
    @NotBlank(message = "Selecione o banco de destino")
    private String destinationBankId;
    @NotNull(message = "Informe a data da transferência")
    private LocalDate transferDate;
    @NotNull(message = "Informe o valor da transferência")
    @Positive(message = "O valor da transferência deve ser maior que zero")
    private BigDecimal value;
}
