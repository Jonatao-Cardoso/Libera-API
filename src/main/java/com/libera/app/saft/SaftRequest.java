package com.libera.app.saft;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SaftRequest {

    @NotNull(message = "Informe a data de inicio")
    private LocalDate start;
    @NotNull(message = "Informe a data de fim")
    private LocalDate end;

}
