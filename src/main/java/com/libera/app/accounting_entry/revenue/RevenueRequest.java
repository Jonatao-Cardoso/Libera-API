package com.libera.app.accounting_entry.revenue;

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
public class RevenueRequest {
    private String id;
    @NotBlank(message = "Selecione a entrada do dinheiro")
    @NotNull(message = "Selecione a entrada do dinheiro")
    @NotEmpty(message = "Selecione a entrada do dinheiro")
    private String bankId;
    @NotNull(message = "Selecione o grupo de conta")
    @NotEmpty(message = "Selecione o grupo de conta")
    @NotBlank(message = "Selecione o grupo de conta")
    private String groupId;
    private String subGroupId;
    
    @NotNull(message = "Informe o valor da receita")
    private BigDecimal value;
    @NotNull(message = "Informe a data da receita")
    private LocalDate date;

}
