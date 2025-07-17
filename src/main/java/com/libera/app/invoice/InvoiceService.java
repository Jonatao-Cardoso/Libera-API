package com.libera.app.invoice;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.libera.app.article.ArticleMapper;
import com.libera.app.bank.BankMapper;
import com.libera.app.bank.BankRepository;
import com.libera.app.customer.LogoStatus;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.customer.customer.CustomerMapper;
import com.libera.app.customer.customer.CustomerRepository;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.invoice.lines.InvoiceLineMapper;
import com.libera.app.invoice.resume.InvoiceResumeMapper;
import com.libera.app.moviment.Moviment;
import com.libera.app.moviment.MovimentNature;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.RSA;
import com.libera.app.utils.RSAKeyPairGenerator;
import com.libera.app.utils.Util;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
@RequiredArgsConstructor
public class InvoiceService {

        private final InvoiceRepository repository;
        private final InvoiceMapper mapper;
        private final InvoiceLineMapper lineMapper;
        private final InvoiceResumeMapper invoiceResumeMapper;
        private final InvoiceSequenceRepository sequenceRepository;
        private final BankRepository bankRepository;
        private final CustomerRepository customerRepository;
        private final CustomerMapper customerMapper;
        private final BankMapper bankMapper;
        private final ArticleMapper articleMapper;

        @Value("${application.backend.url}")
        private String backendUrl;

        @Transactional
        public String getNextInvoiceNumber(InvoiceType invoiceType, User user) {
                var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(), invoiceType, false);
                int nextNumber = sequence.getNextNumber();
                return getInvoiceNumber(invoiceType, nextNumber, LocalDate.now().getYear());
        }

        private InvoiceSequence getSequence(CustomerCompany company, int year, InvoiceType type, boolean save) {
                return sequenceRepository
                                .findByCustomerCompanyAndYearAndInvoiceType(company, LocalDate.now().getYear(), type)
                                .orElseGet(() -> {
                                        InvoiceSequence newSeq = new InvoiceSequence();
                                        newSeq.setYear(year);
                                        newSeq.setInvoiceType(type);
                                        newSeq.setCustomerCompany(company);
                                        newSeq.setNextNumber(1);

                                        if (save) {
                                                sequenceRepository.save(newSeq);
                                        }

                                        return newSeq;
                                });
        }

        private String getInvoiceNumber(InvoiceType type, int number, int year) {
                if (type.equals(InvoiceType.PROFORMA)) {
                        return "PP " + year + "/" + String.format("%04d", number);
                } else if (type.equals(InvoiceType.FATURA)) {
                        return "FT " + year + "/" + String.format("%04d", number);
                } else if (type.equals(InvoiceType.FATURA_RECIBO)) {
                        return "FR " + year + "/" + String.format("%04d", number);
                } else if (type.equals(InvoiceType.RECIBO)) {
                        return "RC " + year + "/" + String.format("%04d", number);
                } else {
                        return "NC " + year + "/" + String.format("%04d", number);
                }
        }

        @Transactional
        public String createInvoice(InvoiceRequest request, User user) throws Exception {
                if (request.getInvoiceType() == InvoiceType.PROFORMA && request.getDueDate() == null) {
                        throw new EntityNotFoundException("É necessário informar a data de vencimento");
                }

                var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(),
                                request.getInvoiceType(),
                                true);

                int nextNumber = sequence.getNextNumber();

                String invoiceNumber = getInvoiceNumber(request.getInvoiceType(), nextNumber,
                                LocalDate.now().getYear());

                var bank = bankRepository.findById(Base64Converter.base64ToNumber(request.getBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

                var customer = customerRepository.findById(Base64Converter.base64ToNumber(request.getCustomerId()))
                                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado"));

                var invoice = mapper.toEntity(request, nextNumber, invoiceNumber, lineMapper, invoiceResumeMapper);

                invoice.setCreatedBy(user);
                invoice.setCustomerCompany(user.getCustomerCompany());
                invoice.setCustomer(customer);
                invoice.setBank(bank);
                invoice.setInvoiceDate(LocalDateTime.now());
                invoice.setDueDate(request.getDueDate());

                if (invoice.getInvoiceType()
                                .equals(InvoiceType.FATURA_RECIBO)) {
                        invoice.getMoviments().add(generateMoviment(invoice, MovimentNature.IN));
                }

                // Calcula hash total
                String totalHash = calculateTotalHash(invoice);

                // Gera assinatura digital
                String assinatura = generateSignature(invoice, totalHash, nextNumber,
                                user.getCustomerCompany().getId());
                invoice.setHashMsg(assinatura);

                repository.save(invoice);

                sequence.setNextNumber(nextNumber + 1);
                sequenceRepository.save(sequence);

                return Base64Converter.numberToBase64(invoice.getId());
        }

        private com.libera.app.moviment.DocumentType getDocumentType(String movimentType) {
                return com.libera.app.moviment.DocumentType.valueOf(movimentType);
        }

        public InvoiceResponse getInvoice(String invoiceId, User user) {
                return repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(invoiceId),
                                                user.getCustomerCompany().getId())
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrada"));
        }

        public List<InvoiceResponse> getInvoicesByType(InvoiceType invoiceType, User user) {
                return repository
                                .findAllByInvoiceTypeAndCustomerCompanyId(invoiceType,
                                                user.getCustomerCompany().getId())
                                .stream()
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .toList();
        }

        public List<InvoiceResponse> getInvoicesByTypeAndSearch(InvoiceType invoiceType, String search, User user) {
                return repository
                                .findAllByInvoiceTypeAndCustomerCompanyIdAndSearching(invoiceType,
                                                user.getCustomerCompany().getId(),
                                                "%" + search + "%")
                                .stream()
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .toList();
        }

        public byte[] downloadInvoice(InvoiceResponse invoice, CustomerCompany company) throws Exception {

                String logoUrl = company.getLogoStatus() == LogoStatus.DEFAULT
                                ? backendUrl + "/public/files/download?file=./uploads/default-logo.png"
                                : backendUrl + "/public/files/download?file="
                                                + company.getLogoFileName();

                Map<String, Object> parameters = new HashMap<>();
                Map<String, Object> parameters2 = new HashMap<>();
                parameters.put("picture", logoUrl);
                parameters.put("companyName", company.getCompanyName());
                parameters.put("companyNif", company.getCompanyNif());
                parameters.put("companyAddress", company.getCompanyAddress());
                // parameters.put("companyEmail", company.getCompa());
                // parameters.put("companyPhone", company.getCompanyAddress());

                parameters.put("invoiceNumber", invoice.getInvoiceNumber());
                parameters.put("invoiceDate", invoice.getInvoiceDate()
                                .format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                if (invoice.getInvoiceType() == InvoiceType.PROFORMA) {
                        parameters.put("invoiceDueDate", invoice.getDueDate()
                                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                }

                if (invoice.getInvoiceType() == InvoiceType.NOTA_CREDITO) {
                        parameters.put("origin", invoice.getParentInvoice().getInvoiceNumber());
                        parameters.put("motive",
                                        invoice.getAnulationMotive().equals(InvoiceAnulationMotive.ADJUST) ? "Alteração"
                                                        : "Anulação");
                        parameters.put("motiveText",
                                        !invoice.getAnulationMotiveDescription().isEmpty()
                                                        && invoice.getParentInvoice()
                                                                        .getAnulationMotiveDescription() != null
                                                                                        ? invoice.getAnulationMotiveDescription()
                                                                                        : "");
                }

                parameters.put("customerName", invoice.getCustomer().getName());
                parameters.put("customerNif", invoice.getCustomer().getNif());
                parameters.put("customerAddress", invoice.getCustomer().getAddress());
                parameters.put("customerEmail", invoice.getCustomer().getEmail());
                parameters.put("customerPhone", invoice.getCustomer().getPhone());
                parameters.put("userWhoCreated", invoice.getUserWhoCreated());
                parameters.put("obs", invoice.getObservation());
                parameters.put("externalInvoiceNumber", invoice.getExternalInvoiceNumber());
                parameters.put("isExternal", invoice.getIsExternal());
                parameters.put("hash", extrairCaracteres(invoice.getHashMsg()));

                // Sumário da Fatura
                parameters.put("totalMercadoria", String.format("%,.2f", invoice.getTotal()));
                parameters.put("totalDesconto", String.format("%,.2f", invoice.getDiscountAmount()));
                parameters.put("porcentoDesconto", invoice.getDiscountPercentage());
                parameters.put("totalImposto",
                                String.format("%,.2f", invoice.getTaxAmount()));
                parameters.put("totalRetencao", String.format("%,.2f", invoice.getRetentionAmount()));
                parameters.put("porcentRetencao", invoice.getRetentionPercentage());
                parameters.put("totalFatura", String.format("%,.2f", invoice.getTotalAmount()));

                // Dados Bancarios da Fatura
                if (invoice.getBank().getBankAcronym().equals("CASH")) {
                        parameters.put("bank", "Caixa");
                        parameters.put("account", "Caixa");
                        parameters.put("iban", "Caixa");
                        parameters.put("bankAdress", "");

                } else {
                        parameters.put("bank", Util.getBancoNome(invoice.getBank().getBankAcronym()));
                        parameters.put("account", invoice.getBank().getNumber());
                        parameters.put("iban", invoice.getBank().getIban());
                        parameters.put("bankAdress", invoice.getBank().getAddress());
                }

                InputStream reportStream = getClass()
                                .getResourceAsStream("/jrxml/" + getJxmlTemplate(invoice.getInvoiceType()));

                InputStream reportStreamSubreport = getClass()
                                .getResourceAsStream("/jrxml/taxResume.jrxml");

                JasperReport subReport = JasperCompileManager.compileReport(reportStreamSubreport);

                if (invoice.getInvoiceType().equals(InvoiceType.RECIBO)) {
                        ListaRecibo listaRecibo = new ListaRecibo();
                        listaRecibo.setInvoiceNumber(invoice.getParentInvoice().getInvoiceNumber());
                        listaRecibo.setIssueDate(
                                        invoice.getParentInvoice().getInvoiceDate()
                                                        .format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                        listaRecibo.setTotalTax(invoice.getTaxAmount());
                        listaRecibo.setTotalDocument(invoice.getParentInvoice().getTotalAmount());

                        parameters.put("invoiceDatasetParameter", new JRBeanCollectionDataSource(List.of(listaRecibo)));
                } else {
                        parameters.put("invoiceDatasetParameter", new JRBeanCollectionDataSource(invoice.getLines()));
                }

                parameters.put("reportParameter", subReport);
                parameters2.put("datasourceParameter", new JRBeanCollectionDataSource(invoice.getResumes()));
                parameters.put("resumeParameter", parameters2);

                JasperReport report = JasperCompileManager.compileReport(reportStream);
                JasperPrint jasperPrint = JasperFillManager.fillReport(
                                report, parameters, new JREmptyDataSource());

                ByteArrayOutputStream pdfOutputStream = new ByteArrayOutputStream();
                JasperExportManager.exportReportToPdfStream(jasperPrint, pdfOutputStream);

                // Retornar o PDF como um array de bytes
                return pdfOutputStream.toByteArray();

        }

        private String getJxmlTemplate(InvoiceType invoiceType) {
                if (invoiceType.equals(InvoiceType.PROFORMA)) {
                        return "proforma.jrxml";
                } else if (invoiceType.equals(InvoiceType.FATURA)) {
                        return "fatura.jrxml";
                } else if (invoiceType.equals(InvoiceType.FATURA_RECIBO)) {
                        return "fatura_recibo.jrxml";
                } else if (invoiceType.equals(InvoiceType.RECIBO)) {
                        return "recibo.jrxml";
                } else {
                        return "nota_credito.jrxml";
                }
        }

        private String extrairCaracteres(String entrada) {
                if (entrada.length() >= 31) {
                        StringBuilder str = new StringBuilder();
                        str.append(entrada.charAt(0));
                        str.append(entrada.charAt(10));
                        str.append(entrada.charAt(20));
                        str.append(entrada.charAt(30));

                        return str.toString();
                }

                return null;
        }

        @Transactional
        public String createReceipt(InvoiceReceiptRequest request, User user) throws Exception {
                var parentInvoice = repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(request.getInvoiceId()),
                                                user.getCustomerCompany().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));
                parentInvoice.setFaturaTransformedToRecibo(true);

                var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(), InvoiceType.RECIBO,
                                true);

                int nextNumber = sequence.getNextNumber();

                String invoiceNumber = getInvoiceNumber(InvoiceType.RECIBO, nextNumber, LocalDate.now().getYear());

                var receipt = new Invoice();
                receipt.setNumber(nextNumber);
                receipt.setYear(LocalDate.now().getYear());
                receipt.setInvoiceParent(parentInvoice);
                receipt.setInvoiceType(InvoiceType.RECIBO);
                receipt.setInvoiceNumber(invoiceNumber);
                receipt.setPaymentDate(request.getPaymentDate());
                receipt.setRetention(parentInvoice.getRetentionAmount() != null
                                && parentInvoice.getRetentionAmount().compareTo(BigDecimal.ZERO) == 1);
                receipt.setRetentionPercentage(6.5);
                receipt.setCreatedBy(user);
                receipt.setInvoiceDate(LocalDateTime.now());
                receipt.setTaxAmount(BigDecimal.ZERO);
                receipt.setTotal(parentInvoice.getTotal());
                receipt.setTotalAmount(parentInvoice.getTotalAmount());
                receipt.setDiscountAmount(parentInvoice.getDiscountAmount());
                receipt.setDiscountPercentage(parentInvoice.getDiscountPercentage());
                receipt.setRetentionAmount(parentInvoice.getRetentionAmount());
                receipt.setRetentionPercentage(parentInvoice.getRetentionPercentage());
                receipt.setCustomerCompany(user.getCustomerCompany());
                receipt.setCustomer(parentInvoice.getCustomer());
                receipt.setBank(parentInvoice.getBank());
                receipt.setObservation(parentInvoice.getObservation());
                receipt.setMoviments(new ArrayList<>());

                receipt.getMoviments().add(generateMoviment(receipt, MovimentNature.IN));

                // Calcula hash total
                String totalHash = calculateTotalHash(receipt);

                // Gera assinatura digital
                String assinatura = generateSignature(receipt, totalHash, nextNumber,
                                user.getCustomerCompany().getId());
                receipt.setHashMsg(assinatura);

                repository.save(receipt);
                repository.save(parentInvoice);

                sequence.setNextNumber(nextNumber + 1);
                sequenceRepository.save(sequence);

                return Base64Converter.numberToBase64(receipt.getId());
        }

        @Transactional
        public String createCreditNote(InvoiceRequest request, User user) throws Exception {
                if (request.getInvoiceType() == InvoiceType.NOTA_CREDITO
                                && request.getAnulationMotive().equals(InvoiceAnulationMotive.UNDEFINED)) {
                        throw new EntityNotFoundException("É necessário selecionar um motivo");
                }

                var parentInvoice = repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(request.getInvoiceId()),
                                                user.getCustomerCompany().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));

                var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(),
                                InvoiceType.NOTA_CREDITO,
                                true);

                int nextNumber = sequence.getNextNumber();

                String invoiceNumber = getInvoiceNumber(InvoiceType.NOTA_CREDITO, nextNumber,
                                LocalDate.now().getYear());

                var invoice = mapper.toEntity(request, nextNumber, invoiceNumber, lineMapper, invoiceResumeMapper);

                invoice.setInvoiceParent(parentInvoice);
                invoice.setCreatedBy(user);
                invoice.setCustomerCompany(parentInvoice.getCustomerCompany());
                invoice.setCustomer(parentInvoice.getCustomer());
                invoice.setBank(parentInvoice.getBank());
                invoice.setInvoiceDate(LocalDateTime.now());
                invoice.setDueDate(request.getDueDate());

                if (parentInvoice.getInvoiceType().equals(InvoiceType.FATURA)) {
                        parentInvoice.setFaturaTransformedToNota(true);
                        if (parentInvoice.getFaturaTransformedToRecibo()) {
                                parentInvoice.setFaturaReciboTransformedToNota(true);

                                invoice.getMoviments().add(generateMoviment(invoice, MovimentNature.OUT));
                        }
                } else if (parentInvoice.getInvoiceType().equals(InvoiceType.FATURA_RECIBO)) {
                        parentInvoice.setFaturaReciboTransformedToNota(true);
                        invoice.getMoviments().add(generateMoviment(invoice, MovimentNature.OUT));
                }

                parentInvoice.setInvoiceStatus(
                                invoice.getAnulationMotive().equals(InvoiceAnulationMotive.ANULL)
                                                ? InvoiceStatus.ANULLED
                                                : InvoiceStatus.NORMAL);

                // Calcula hash total
                String totalHash = calculateTotalHash(invoice);

                // Gera assinatura digital
                String assinatura = generateSignature(invoice, totalHash, nextNumber,
                                user.getCustomerCompany().getId());
                invoice.setHashMsg(assinatura);

                repository.save(invoice);
                repository.save(parentInvoice);

                sequence.setNextNumber(nextNumber + 1);
                sequenceRepository.save(sequence);

                return Base64Converter.numberToBase64(invoice.getId());
        }

        @Transactional
        public String createFatura(InvoiceRequest request, User user) throws Exception {
                var parentInvoice = repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(request.getInvoiceId()),
                                                user.getCustomerCompany().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrado"));

                parentInvoice.setProformaTransformed(true);

                var sequence = getSequence(user.getCustomerCompany(), LocalDate.now().getYear(), InvoiceType.FATURA,
                                true);

                int nextNumber = sequence.getNextNumber();

                String invoiceNumber = getInvoiceNumber(InvoiceType.FATURA, nextNumber, LocalDate.now().getYear());

                var invoice = mapper.toEntity(request, nextNumber, invoiceNumber, lineMapper, invoiceResumeMapper);

                invoice.setInvoiceParent(parentInvoice);
                invoice.setCreatedBy(user);
                invoice.setCustomerCompany(parentInvoice.getCustomerCompany());
                invoice.setCustomer(parentInvoice.getCustomer());
                invoice.setBank(parentInvoice.getBank());
                invoice.setInvoiceDate(LocalDateTime.now());
                invoice.setDueDate(request.getDueDate());

                // Calcula hash total
                String totalHash = calculateTotalHash(invoice);

                // Gera assinatura digital
                String assinatura = generateSignature(invoice, totalHash, nextNumber,
                                user.getCustomerCompany().getId());
                invoice.setHashMsg(assinatura);

                repository.save(invoice);
                repository.save(parentInvoice);

                sequence.setNextNumber(nextNumber + 1);
                sequenceRepository.save(sequence);

                return Base64Converter.numberToBase64(invoice.getId());
        }

        private Moviment generateMoviment(Invoice invoice, MovimentNature nature) {
                Moviment moviment = new Moviment();
                moviment.setDescription(invoice.getInvoiceNumber());
                moviment.setDocumentType(getDocumentType(invoice.getInvoiceType().name()));
                moviment.setCustomerCompany(invoice.getCustomerCompany());
                moviment.setSaida(nature.equals(MovimentNature.OUT) ? invoice.getTotalAmount() : BigDecimal.ZERO);
                moviment.setEntrada(nature.equals(MovimentNature.IN) ? invoice.getTotalAmount() : BigDecimal.ZERO);
                moviment.setNature(nature);
                moviment.setBank(invoice.getBank());
                moviment.setAccountingEntry(null);
                moviment.setInvoice(invoice);

                return moviment;
        }

        public BigDecimal getTotalInvoices(User user) {
                return repository.getTotalInvoicesByType(user.getCustomerCompany().getId());
        }

        public BigDecimal getTotalTaxes(User user) {
                return repository.getTotalTaxesToPay(user.getCustomerCompany().getId());
        }

        /**
         * Calcula o hash total para assinatura da fatura
         */
        private String calculateTotalHash(Invoice invoice) {
                BigDecimal result;
                if (invoice.getInvoiceType().equals(InvoiceType.RECIBO)) {
                        result = invoice.getInvoiceParent().getTotal().add(invoice.getInvoiceParent().getTaxAmount())
                                        .subtract(invoice.getInvoiceParent().getRetentionAmount());
                } else {
                        result = invoice.getTotal().add(invoice.getTaxAmount());
                }

                return result.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
        }

        /**
         * Gera assinatura digital para a fatura
         */
        private String generateSignature(Invoice invoice, String totalHash, int control, Long companyId)
                        throws Exception {
                RSAKeyPairGenerator pair = new RSAKeyPairGenerator();
                pair.loadKeysFromResources();

                String invoiceNo = invoice.getInvoiceNumber();
                String dadosAssinar;

                String invoiceDate = invoice.getInvoiceDate()
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

                if (control == 1) {
                        dadosAssinar = invoiceDate.split(" ")[0] + ";"
                                        + invoiceDate.replace(" ", "T") + ";" +
                                        invoiceNo + ";" + totalHash;
                } else {
                        dadosAssinar = invoiceDate.split(" ")[0] + ";"
                                        + invoiceDate.replace(" ", "T") + ";" +
                                        invoiceNo + ";" + totalHash + ";" +
                                        repository.findLastInvoiceHashByTypeAndCompanyId(invoice.getInvoiceType(),
                                                        companyId).get();
                }

                System.out.println(dadosAssinar);

                // Assina a mensagem
                String signature = RSA.sign(dadosAssinar, pair.getPrivateKey());

                // Verifica a assinatura (opcional, apenas para conferência)
                boolean isCorrect = RSA.verify(dadosAssinar, signature, pair.getPublicKey());

                return signature;
        }

        public List<InvoiceResponse> getCompanyInvoicesByType(InvoiceType invoiceType, String companyId) {
                return repository
                                .findAllByInvoiceTypeAndCustomerCompanyId(invoiceType,
                                                Base64Converter.base64ToNumber(companyId))
                                .stream()
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .toList();
        }

        public List<InvoiceResponse> getCompanyInvoicesByTypeAndSearch(InvoiceType invoiceType, String search,
                        String companyId) {

                return repository
                                .findAllByInvoiceTypeAndCustomerCompanyIdAndSearching(invoiceType,
                                                Base64Converter.base64ToNumber(companyId),
                                                "%" + search + "%")
                                .stream()
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .toList();
        }

        public List<InvoiceResponse> getInvoicesByTypeAndDateInterval(InvoiceType invoiceType, LocalDate startDate,
                        LocalDate endDate,
                        User user) {
                return repository
                                .findAllByInvoiceTypeAndCustomerCompanyIdAndDateInterval(invoiceType,
                                                user.getCustomerCompany().getId(),
                                                startDate, endDate)
                                .stream()
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .toList();
        }

        public List<InvoiceResponse> getCompanyInvoicesByTypeAndDateInterval(InvoiceType invoiceType,
                        LocalDate startDate,
                        LocalDate endDate, String companyId) {
                return repository
                                .findAllByInvoiceTypeAndCustomerCompanyIdAndDateInterval(invoiceType,
                                                Base64Converter.base64ToNumber(companyId), startDate, endDate)
                                .stream()
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .toList();
        }

        public InvoiceResponse getInvoiceAdmin(String invoiceId, String companyId) {
                return repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(invoiceId),
                                                Base64Converter.base64ToNumber(companyId))
                                .map(invoice -> mapper.toResponse(invoice, articleMapper, customerMapper, bankMapper,
                                                lineMapper, invoiceResumeMapper))
                                .orElseThrow(() -> new EntityNotFoundException("Documento não encontrada"));
        }
}
