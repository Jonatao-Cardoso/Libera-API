package com.libera.app.subclasse;

import java.util.List;

import com.libera.app.conta.ContaResponse;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class SubclasseResponse {
    private String id;
    private String codigo;
    private String nome;
    private Long classeId;
    private String classeCodigo;
    private String classeDescricao;
    private List<ContaResponse> contas;
}
