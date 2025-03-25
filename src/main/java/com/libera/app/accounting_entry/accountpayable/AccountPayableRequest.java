package com.libera.app.accounting_entry.accountpayable;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AccountPayableRequest {
    private String id;
    @NotNull(message = "Selecione um fornecedor")
    @NotEmpty(message = "Selecione um fornecedor")
    @NotBlank(message = "Selecione um fornecedor")
    private String vendorId;
    @NotNull(message = "Selecione o grupo de conta")
    @NotEmpty(message = "Selecione o grupo de conta")
    @NotBlank(message = "Selecione o grupo de conta")
    private String groupId;
    private String subGroupId;

    @NotNull(message = "Informe a data de emissão")
    private LocalDate issueDate;
    @NotNull(message = "Informe a data de vencimento")
    private LocalDate dueDate;
    private Boolean retention;
    private BigDecimal retentionValue;
    private BigDecimal taxValue;
    @NotNull(message = "Informe o valor total")
    private BigDecimal totalValue;
    private Double discount;
    @NotNull(message = "Selecione o tipo de imposto")
    @NotEmpty(message = "Selecione o tipo de imposto")
    @NotBlank(message = "Selecione o tipo de imposto")
    private String typeOfTax;
    @NotNull(message = "Selecione o tipo de documento")
    private EntryDocumentType documentType;
}
