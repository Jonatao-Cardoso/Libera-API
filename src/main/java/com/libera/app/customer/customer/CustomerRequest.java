package com.libera.app.customer.customer;

import jakarta.validation.constraints.Email;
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
public class CustomerRequest {
    @NotBlank(message = "Informe o nome do cliente")
    @NotNull(message = "Informe o nome do cliente")
    @NotEmpty(message = "Informe o nome do cliente")
    private String name;
    @NotBlank(message = "Informe o email do cliente")
    @NotNull(message = "Informe o email do cliente")
    @NotEmpty(message = "Informe o email do cliente")
    @Email(message = "Email do cliente mal formatado")
    private String email;
    private String phone;
    private String address;
    @NotBlank(message = "Informe o nif do cliente")
    @NotNull(message = "Informe o nif do cliente")
    @NotEmpty(message = "Informe o nif do cliente")
    private String nif;
    @NotNull(message = "Selecione o tipo do cliente")
    private CustomerType type;
}
