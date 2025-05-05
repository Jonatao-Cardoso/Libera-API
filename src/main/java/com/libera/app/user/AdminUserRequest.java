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
public class AdminUserRequest {
    @NotNull(message = "Informe o nome do administrador")
    @NotEmpty(message = "Informe o nome do administrador")
    @NotBlank(message = "Informe o nome do administrador")
    private String userFullname;
    @NotNull(message = "Informe o email do administrador")
    @NotEmpty(message = "Informe o email do administrador")
    @NotBlank(message = "Informe o email do administrador")
    @Email(message = "Informe o email do administrador")
	private String userEmail;
	@NotNull(message = "Informe o telemóvel")
    @NotEmpty(message = "Informe o telemóvel")
    @NotBlank(message = "Informe o telemóvel")
    private String userPhone;
    @NotNull(message = "Informe a palavra-passe do administrador")
    @NotEmpty(message = "Informe a palavra-passe do administrador")
    @NotBlank(message = "Informe a palavra-passe do administrador")
	private String userPassword;
    @NotNull(message = "Selecione um privílegio de acesso")
    @NotEmpty(message = "Selecione um privílegio de acesso")
    @NotBlank(message = "Selecione um privílegio de acesso")
    private String role;
}
