package com.libera.app.moviment;

import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimentService {

    private final MovimentRepository movimentRepository;

    public List<MovimentResponse> allMovimentsByCompany(User user) {
        return movimentRepository.findAllByCustomerCompanyId(user.getCustomerCompany().getId()).stream()
                .map(moviment -> MovimentResponse.builder()
                        .id(Base64Converter.numberToBase64(moviment.getId()))
                        .description(moviment.getDescription())
                        .entrada(moviment.getEntrada())
                        .saida(moviment.getSaida())
                        .saldo(moviment.getSaldo())
                        .documentType(moviment.getDocumentType())
                        .date(moviment.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                        .build())
                .toList();
    }

}
