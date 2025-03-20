package com.libera.app.subclasse;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SubclasseService {

        private final SubclasseRepository repository;

        public List<SubclasseResponse> buscarTodasSubclassesPelaClasseId(Long classeId) {
                return repository.buscarTodasSubclassesPelaClasseId(classeId)
                                .stream()
                                .map((item) -> SubclasseMapper.toSubclasseResponse(item)).toList();
        }

        public List<SubclasseResponse> buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(Long classeId,
                        String busca) {
                return repository
                                .buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(classeId,
                                                "%" + busca + "%")
                                .stream().map((item) -> SubclasseMapper.toSubclasseResponse(item)).toList();
        }

        public List<SubclasseResponse> buscarTodasSubclasses() {
                return repository.buscarTodasSubclasses().stream()
                                .map((item) -> SubclasseMapper.toSubclasseResponse(item)).toList();
        }

        public List<SubclasseResponse> buscarTodasSubclassesMaisNomeECodigoDeConta(
                        String busca) {
                return repository.buscarTodasSubclassesMaisNomeECodigoDeConta("%" + busca + "%").stream()
                                .map((item) -> SubclasseMapper.toSubclasseResponse(item)).toList();
        }

        public SubclasseResponse buscarTodasSubclassesPeloCodigo(String codigo) {
                return repository.findSubclassePeloCodigo(codigo, codigo.length() + 2)
                                .map((item) -> SubclasseMapper.toSubclasseResponse(item)).orElseThrow(
                                                () -> new EntityNotFoundException("Subclasse com o código " + codigo
                                                                + " não encontrada!"));
        }
}
