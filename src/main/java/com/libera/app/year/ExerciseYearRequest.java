package com.libera.app.year;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ExerciseYearRequest {
    @NotNull(message = "Informe um ano")
    private Integer year;
    @NotNull(message = "Informe uma descrição")
    private String description;
    @NotNull(message = "Informe o estado")
    private Boolean status;
}
