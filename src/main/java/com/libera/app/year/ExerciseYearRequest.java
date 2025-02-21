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
    @NotNull(message = "Informe o ano do exercício")
    private int year;
    @NotNull(message = "Informe a designação do exercício")
    private String description;
    @NotNull(message = "Informe o status do exercício")
    private Boolean status;
}
