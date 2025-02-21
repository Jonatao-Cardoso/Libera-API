package com.libera.app.department;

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
public class DepartmentRequest {

    @NotNull(message = "Informe o nome do departamento")
    @NotEmpty(message = "Informe o nome do departamento")
    @NotBlank(message = "Informe o nome do departamento")
    private String name;
    private String acronym;

}
