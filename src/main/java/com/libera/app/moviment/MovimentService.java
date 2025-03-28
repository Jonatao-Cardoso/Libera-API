package com.libera.app.moviment;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MovimentService {

        private final MovimentRepository movimentRepository;
        private final MovimentMapper mapper;

        public MovimentDTO allMovimentsByCompany(User user) {
                BigDecimal entrada = movimentRepository.findAllMovimentsIn(user.getCustomerCompany().getId());
                BigDecimal saida = movimentRepository.findAllMovimentsOut(user.getCustomerCompany().getId());
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentRepository
                                                .findAllByCustomerCompanyId(user.getCustomerCompany().getId()).stream()
                                                .map(mapper::toResponse)
                                                .toList())
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyAndDateInterval(LocalDate start, LocalDate end, User user) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInDateInterval(start, end,
                                user.getCustomerCompany().getId());
                BigDecimal saida = movimentRepository.findAllMovimentsOutDateInterval(start, end,
                                user.getCustomerCompany().getId());
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentRepository
                                                .allMovimentsByCompanyAndDateInterval(start, end,
                                                                user.getCustomerCompany().getId())
                                                .stream()
                                                .map(mapper::toResponse)
                                                .toList())
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyAndBank(String bankId, User user) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInByBank(Base64Converter.base64ToNumber(bankId),
                                user.getCustomerCompany().getId());
                BigDecimal saida = movimentRepository.findAllMovimentsOutByBank(Base64Converter.base64ToNumber(bankId),
                                user.getCustomerCompany().getId());
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentRepository
                                                .allMovimentsByCompanyAndBank(Base64Converter.base64ToNumber(bankId),
                                                                user.getCustomerCompany().getId())
                                                .stream()
                                                .map(mapper::toResponse)
                                                .toList())
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyAndDateIntervalAndBank(String bankId, LocalDate start, LocalDate end,
                        User user) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInDateIntervalAndBank(
                                Base64Converter.base64ToNumber(bankId), start, end,
                                user.getCustomerCompany().getId());
                BigDecimal saida = movimentRepository.findAllMovimentsOutDateIntervalAndBank(
                                Base64Converter.base64ToNumber(bankId), start, end,
                                user.getCustomerCompany().getId());
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentRepository
                                                .allMovimentsByCompanyAndDateIntervalAndBank(
                                                                Base64Converter.base64ToNumber(bankId), start, end,
                                                                user.getCustomerCompany().getId())
                                                .stream()
                                                .map(mapper::toResponse)
                                                .toList())
                                .build();
        }

}
