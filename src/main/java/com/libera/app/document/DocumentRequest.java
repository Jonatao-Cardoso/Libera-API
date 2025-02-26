package com.libera.app.document;

import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.document.type.DocumentType;
import com.libera.app.year.ExerciseYear;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
public class DocumentRequest {
    
    @NotNull(message = "Informe o nome do documento")
    @NotEmpty(message = "Informe o nome do documento")
    @NotBlank(message = "Informe o nome do documento")
    private String name;
    @NotNull(message = "Informe o mês do documento")
    private Integer documentMonth;
    @NotNull(message = "Informe o ano do documento")
    private Integer documentYear;
    
    private String exerciseYearId;

    @NotNull(message = "Selecione o tipo de documento")
    @NotEmpty(message = "Selecione o tipo de documento")
    @NotBlank(message = "Selecione o tipo de documento")
    private String documentTypeId;

    @NotNull(message = "Selecione a empresa cliente")
    @NotEmpty(message = "Selecione a empresa cliente")
    @NotBlank(message = "Selecione a empresa cliente")
    private String customerCompanyId;
}
