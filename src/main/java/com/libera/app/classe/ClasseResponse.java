package com.libera.app.classe;

import java.util.List;

import com.libera.app.subclasse.SubclasseResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder
public class ClasseResponse {
    private String id;
    private String codigo;
    private String nome;
    private List<SubclasseResponse> subclasses;
}
