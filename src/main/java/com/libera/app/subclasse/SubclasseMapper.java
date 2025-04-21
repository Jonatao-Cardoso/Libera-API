package com.libera.app.subclasse;

import org.springframework.stereotype.Service;

import com.libera.app.conta.ContaMapper;

@Service
public class SubclasseMapper {
    public static SubclasseResponse toSubclasseResponse(Subclasse subclasse) {
        
        return SubclasseResponse.builder()
                .id(subclasse.getId())
                .codigo(subclasse.getCodigo())
                .nome(subclasse.getDescricao())
                .classeCodigo(subclasse.getClasse().getCodigo())
                .classeDescricao(subclasse.getClasse().getNome())
                .classeId(subclasse.getClasse().getId())
                .contas(subclasse.getContas().stream().map(ContaMapper::toContaResponse).toList())
                .build();
    }
}
