package com.libera.app.conta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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
public class ContaRequest {

    @NotEmpty(message = "Informe o código da conta/subconta")
    @NotBlank(message = "Informe o código da conta/subconta")
    @NotNull(message = "Informe o código da conta/subconta")
    private String codigo;
    @NotEmpty(message = "Informe o nome/descrição da conta")
    @NotBlank(message = "Informe o nome/descrição da conta")
    private String nome;
}
