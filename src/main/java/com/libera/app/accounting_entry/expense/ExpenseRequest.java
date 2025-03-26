package com.libera.app.accounting_entry.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseRequest {
    private String id;
    @NotBlank(message = "Selecione a saída do dinheiro")
    @NotNull(message = "Selecione a saída do dinheiro")
    @NotEmpty(message = "Selecione a saída do dinheiro")
    private String bankId;
    @NotBlank(message = "Selecione o tipo de imposto")
    @NotNull(message = "Selecione o tipo de imposto")
    @NotEmpty(message = "Selecione o tipo de imposto")
    private String taxId;

    @NotNull(message = "Selecione o grupo de conta")
    @NotEmpty(message = "Selecione o grupo de conta")
    @NotBlank(message = "Selecione o grupo de conta")
    private String groupId;
    private String subGroupId;

    private BigDecimal taxValue;
    @NotNull(message = "Informe o valor da despesa")
    private BigDecimal value;

    @NotNull(message = "Informe a data da despesa")
    private LocalDate date;

    private Double discount;
}
