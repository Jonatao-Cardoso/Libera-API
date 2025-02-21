package com.libera.app.service;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ServiceRequest {
    @NotNull(message = "Informe o acrônimo do serviço")
    @NotEmpty(message = "Informe o acrônimo do serviço")
    @NotBlank(message = "Informe o acrônimo do serviço")
    private String acronym;
    @NotNull(message = "Informe o nome do serviço")
    @NotEmpty(message = "Informe o nome do serviço")
    @NotBlank(message = "Informe o nome do serviço")
    private String name;
    @NotNull(message = "Informe o valor do serviço")
    @PositiveOrZero(message = "Informe um valor maior ou igual a zero")
    private BigDecimal price;
    @NotNull(message = "Informe o valor da taxa do serviço")
    @PositiveOrZero(message = "Informe um valor maior ou igual a zero")
    private BigDecimal rate;

    private String description;
    private String whenToUse;

    @NotNull(message = "Informe o prazo do serviço")
    private int term;

    @NotNull(message = "Informe o departamento do serviço")
    @NotEmpty(message = "Informe o departamento do serviço")
    @NotBlank(message = "Informe o departamento do serviço")
    private String departmentId;

}
