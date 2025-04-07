package com.libera.app.category;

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
public class CategoryRequest {
    @NotNull(message = "Informe o nome da categoria")
    @NotEmpty(message = "Informe o nome da categoria")
    @NotBlank(message = "Informe o nome da categoria")
    private String name;
    @NotNull(message = "Informe uma referência")
    @NotEmpty(message = "Informe uma referência")
    @NotBlank(message = "Informe uma referência")
    private String ref;
}
