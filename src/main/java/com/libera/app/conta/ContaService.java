package com.libera.app.conta;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.subclasse.SubclasseRepository;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContaService {

        private final ContaRepository contaRepository;

        public List<ContaResponse> buscarTobuscarTodasContasPeloIdDaClassedasContas(String classeId) {

                return contaRepository.findAllByClasseId(Base64Converter.base64ToNumber(classeId)).stream()
                                .map((item) -> ContaMapper.toContaResponse(item))
                                .toList();

        }

}
