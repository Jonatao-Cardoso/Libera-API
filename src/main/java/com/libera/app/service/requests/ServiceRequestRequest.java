package com.libera.app.service.requests;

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
public class ServiceRequestRequest {
    private String comments;
    @NotNull(message = "Selecione o serviço que pretende solicitar")
    @NotEmpty(message = "Selecione o serviço que pretende solicitar")
    @NotBlank(message = "Selecione o serviço que pretende solicitar")
    private String serviceId;
}
