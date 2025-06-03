package com.libera.app.moviment;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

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
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .findAllByCustomerCompanyId(user.getCustomerCompany().getId());

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyAndDateInterval(LocalDate start, LocalDate end, User user) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInDateInterval(start, end,
                                user.getCustomerCompany().getId());
                BigDecimal saida = movimentRepository.findAllMovimentsOutDateInterval(start, end,
                                user.getCustomerCompany().getId());
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .allMovimentsByCompanyAndDateInterval(start, end,
                                                user.getCustomerCompany().getId());

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyAndBank(String bankId, User user) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInByBank(Base64Converter.base64ToNumber(bankId),
                                user.getCustomerCompany().getId());
                BigDecimal saida = movimentRepository.findAllMovimentsOutByBank(Base64Converter.base64ToNumber(bankId),
                                user.getCustomerCompany().getId());
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .allMovimentsByCompanyAndBank(Base64Converter.base64ToNumber(bankId),
                                                user.getCustomerCompany().getId());

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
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
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .allMovimentsByCompanyAndDateIntervalAndBank(
                                                Base64Converter.base64ToNumber(bankId), start, end,
                                                user.getCustomerCompany().getId());

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();

        }

        public MovimentDTO allMovimentsByCompanyId(String companyId) {
                BigDecimal entrada = movimentRepository.findAllMovimentsIn(Base64Converter.base64ToNumber(companyId));
                BigDecimal saida = movimentRepository.findAllMovimentsOut(Base64Converter.base64ToNumber(companyId));
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .findAllByCustomerCompanyId(Base64Converter.base64ToNumber(companyId));

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyIdAndDateInterval(LocalDate start, LocalDate end, String companyId) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInDateInterval(start, end,
                                Base64Converter.base64ToNumber(companyId));
                BigDecimal saida = movimentRepository.findAllMovimentsOutDateInterval(start, end,
                                Base64Converter.base64ToNumber(companyId));
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .allMovimentsByCompanyAndDateInterval(start, end,
                                                Base64Converter.base64ToNumber(companyId));

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyIdAndDateIntervalAndBank(String bankId, LocalDate start, LocalDate end,
                        String companyId) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInDateIntervalAndBank(
                                Base64Converter.base64ToNumber(bankId), start, end,
                                Base64Converter.base64ToNumber(companyId));
                BigDecimal saida = movimentRepository.findAllMovimentsOutDateIntervalAndBank(
                                Base64Converter.base64ToNumber(bankId), start, end,
                                Base64Converter.base64ToNumber(companyId));
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .allMovimentsByCompanyAndDateIntervalAndBank(
                                                Base64Converter.base64ToNumber(bankId), start, end,
                                                Base64Converter.base64ToNumber(companyId));

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();
        }

        public MovimentDTO allMovimentsByCompanyIdAndBank(String bankId, String companyId) {
                BigDecimal entrada = movimentRepository.findAllMovimentsInByBank(Base64Converter.base64ToNumber(bankId),
                                Base64Converter.base64ToNumber(companyId));
                BigDecimal saida = movimentRepository.findAllMovimentsOutByBank(Base64Converter.base64ToNumber(bankId),
                                Base64Converter.base64ToNumber(companyId));
                BigDecimal saldo = entrada != null ? entrada.subtract(saida != null ? saida : BigDecimal.ZERO)
                                : BigDecimal.ZERO.subtract(saida != null ? saida : BigDecimal.ZERO);
                BigDecimal saldoLinha = BigDecimal.ZERO;

                List<MovimentResponse> movimentResponses = new ArrayList<>();
                List<Moviment> moviments = movimentRepository
                                .allMovimentsByCompanyAndBank(Base64Converter.base64ToNumber(bankId),
                                                Base64Converter.base64ToNumber(companyId));

                for (Moviment moviment : moviments) {
                        saldoLinha = saldoLinha
                                        .add(moviment.getEntrada() != null ? moviment.getEntrada() : BigDecimal.ZERO)
                                        .subtract(moviment.getSaida() != null ? moviment.getSaida() : BigDecimal.ZERO);
                        movimentResponses.add(mapper.toResponse(moviment, saldoLinha));
                }

                return MovimentDTO.builder().entrada(entrada).saida(saida).saldo(saldo)
                                .moviments(movimentResponses)
                                .build();
        }

        public List<MonthlyMovimentSummary> getMonthlyMovimentSummary(User user) {
                return movimentRepository.findMonthlyTotalsByCompany(user.getCustomerCompany().getId());
        }

        public byte[] exportMoviments(MovimentDTO movimentsResponse) throws JRException {
                JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(movimentsResponse.getMoviments());

                Map<String, Object> parameters = new HashMap<>();
                parameters.put("listData", dataSource);

                InputStream reportStream = getClass().getResourceAsStream("/jrxml/moviments.jrxml");

                JasperReport report = JasperCompileManager.compileReport(reportStream);
                JasperPrint jasperPrint = JasperFillManager.fillReport(
                                report, parameters, new JREmptyDataSource());

                // Exportar para Excel
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                JRXlsxExporter exporter = new JRXlsxExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));

                // Configuração para o Excel
                SimpleXlsxReportConfiguration reportConfig = new SimpleXlsxReportConfiguration();
                reportConfig.setOnePagePerSheet(false);
                reportConfig.setDetectCellType(true);
                reportConfig.setCollapseRowSpan(false);
                exporter.setConfiguration(reportConfig);

                exporter.exportReport();

                return outputStream.toByteArray();

        }

}
