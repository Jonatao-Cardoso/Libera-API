package com.libera.app.moviment;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.utils.Base64Converter;

@Service
public class MovimentMapper {

    public MovimentResponse toResponse(Moviment moviment, BigDecimal saldo) {
        return MovimentResponse.builder()
                .id(Base64Converter.numberToBase64(moviment.getId()))
                .description(moviment.getDescription())
                .entrada(moviment.getEntrada())
                .saida(moviment.getSaida())
                .saldo(saldo)
                .documentType(moviment.getDocumentType())
                .date(moviment.getDataCriacao()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }
}