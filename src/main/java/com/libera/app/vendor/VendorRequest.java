package com.libera.app.vendor;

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
public class VendorRequest {
    @NotBlank(message = "Informe o nome do fornecedor")
    @NotNull(message = "Informe o nome do fornecedor")
    @NotEmpty(message = "Informe o nome do fornecedor")
    private String name;
    private String email;
    private String phone;
    private String address;
    @NotBlank(message = "Informe o nif do fornecedor")
    @NotNull(message = "Informe o nif do fornecedor")
    @NotEmpty(message = "Informe o nif do fornecedor")
    private String nif;
}
