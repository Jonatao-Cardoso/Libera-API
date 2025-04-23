package com.libera.app.subclasse;

import org.springframework.stereotype.Service;

import com.libera.app.conta.ContaMapper;
import com.libera.app.utils.Base64Converter;

@Service
public class SubclasseMapper {
    public static SubclasseResponse toSubclasseResponse(Subclasse subclasse) {
        
        return SubclasseResponse.builder()
                .id(Base64Converter.numberToBase64(subclasse.getId()))
                .codigo(subclasse.getCodigo())
                .nome(subclasse.getDescricao())
                .classeCodigo(subclasse.getClasse().getCodigo())
                .classeDescricao(subclasse.getClasse().getNome())
                .classeId(subclasse.getClasse().getId())
                .contas(subclasse.getContas().stream().map(ContaMapper::toContaResponse).toList())
                .build();
    }
}
