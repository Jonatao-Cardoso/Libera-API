package com.libera.app.classe;

import org.springframework.stereotype.Service;

import com.libera.app.subclasse.SubclasseMapper;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClasseMapper {

    public static ClasseResponse toClasseResponse(Classe classe) {
        return ClasseResponse.builder()
                .id(Base64Converter.numberToBase64(classe.getId()))
                .codigo(classe.getCodigo())
                .nome(classe.getNome())
                .subclasses( classe.getSubclasses()
                        .stream()
                        .map(SubclasseMapper::toSubclasseResponse)
                        .toList())
                .build();
    }

}
