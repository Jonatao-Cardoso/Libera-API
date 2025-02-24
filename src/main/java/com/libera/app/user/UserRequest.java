package com.libera.app.user;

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
public class UserRequest {
    @NotNull(message = "Informe o nome do usuário administrador")
    @NotEmpty(message = "Informe o nome do usuário administrador")
    @NotBlank(message = "Informe o nome do usuário administrador")
    private String userFullname;
    @NotNull(message = "Informe o email do usuário administrador")
    @NotEmpty(message = "Informe o email do usuário administrador")
    @NotBlank(message = "Informe o email do usuário administrador")
    @Email(message = "Informe o email do usuário administrador")
	private String userEmail;
	private String userPhone;
    @NotNull(message = "Informe a palavra-passe administrador")
    @NotEmpty(message = "Informe a palavra-passe administrador")
    @NotBlank(message = "Informe a palavra-passe administrador")
	private String userPassword;
}
