package com.libera.app.classe;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClasseService {
    private final ClasseRepository classeRepository;

    public List<ClasseResponse> buscarTodasAsClasses() {
        return classeRepository.findAll().stream().map(ClasseMapper::toClasseResponse).toList();
    }

}
