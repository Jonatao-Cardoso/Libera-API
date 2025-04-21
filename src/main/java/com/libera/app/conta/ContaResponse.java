package com.libera.app.conta;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ContaResponse {
    private String id;
    private String codigo;
    private String nome;
    private Boolean defaultAccount;
    private String subClasseId;
    private String subClasseDescricao;
    private String subClasseCodigo;
    private String contaPaiId;
    private String contaPaiCodigo;
    private String contaPaiNome;
}
