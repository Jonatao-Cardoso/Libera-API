package com.libera.app.accounting_entry;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.libera.app.accounting_entry.accountpayable.AccountPayableMapper;
import com.libera.app.accounting_entry.accountpayable.AccountPayableRepository;
import com.libera.app.accounting_entry.accountpayable.AccountPayableStatus;
import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistory;
import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistoryMapper;
import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistoryRequest;
import com.libera.app.accounting_entry.expense.ExpenseMapper;
import com.libera.app.accounting_entry.expense.ExpenseRepository;
import com.libera.app.accounting_entry.revenue.RevenueMapper;
import com.libera.app.accounting_entry.revenue.RevenueRepository;
import com.libera.app.accounting_entry.transference.TransferenceMapper;
import com.libera.app.accounting_entry.transference.TransferenceRepository;
import com.libera.app.bank.BankMapper;
import com.libera.app.bank.BankRepository;
import com.libera.app.conta.ContaRepository;
import com.libera.app.customer.company.CustomerCompanyRepository;
import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.exceptions.OperationNotPermittedException;
import com.libera.app.moviment.DocumentType;
import com.libera.app.moviment.Moviment;
import com.libera.app.moviment.MovimentNature;
import com.libera.app.subclasse.SubclasseRepository;
import com.libera.app.tax.TaxRepository;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.FileUtils;
import com.libera.app.vendor.VendorRepository;

import jakarta.transaction.Transactional;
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
public class AccountingEntryService {

        private final AccountingEntryRepository repository;
        private final BankRepository bankRepository;
        private final TransferenceRepository transferenceRepository;
        private final CustomerCompanyRepository companyRepository;
        private final TransferenceMapper transferenceMapper;
        private final VendorRepository vendorRepository;
        private final AccountPayableMapper accountPayableMapper;
        private final AccountPayableRepository payableRepository;
        private final TaxRepository taxRepository;
        private final ExpenseRepository expenseRepository;
        private final RevenueMapper revenueMapper;
        private final ExpenseMapper expenseMapper;
        private final RevenueRepository revenueRepository;
        private final SubclasseRepository subclasseRepository;
        private final ContaRepository contaRepository;
        private final AccountingEntryMapper mapper;
        private final AccountPayableHistoryMapper historyMapper;
        private final BankMapper bankMapper;

        @Value("${application.data-storage}")
        private String storagePath;

        @Transactional(rollbackOn = Exception.class)
        public String createAccountingEntry(AccountingEntryRequest request, User user) {
                var company = companyRepository.findById(user.getCustomerCompany().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Empresa não encontrada"));

                var entry = mapper.toEntity(request, company);

                repository.save(entry);

                if (request.getType().equals(MovimentType.TRANSFERENCE)) {
                        saveTransference(entry, request);
                } else if (request.getType().equals(MovimentType.ACCOUNT_PAYABLE)) {
                        saveAccountPayable(entry, request);
                } else if (request.getType().equals(MovimentType.EXPENSE)) {
                        saveExpense(entry, request);
                } else if (request.getType().equals(MovimentType.REVENUE)) {
                        saveRevenue(entry, request);
                }

                return Base64Converter.numberToBase64(entry.getId());
        }

        private void saveTransference(AccountingEntry entry, AccountingEntryRequest request) {
                var originBank = bankRepository
                                .findById(Base64Converter.base64ToNumber(request.getTransference().getOriginBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco de origem não encontrado"));

                var destinationBank = bankRepository
                                .findById(Base64Converter
                                                .base64ToNumber(request.getTransference().getDestinationBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco de destino não encontrado"));

                if (originBank.getId().equals(destinationBank.getId())) {
                        throw new OperationNotPermittedException("Banco de origem e destino não podem ser iguais");
                }

                BigDecimal currentBalanceOriginBank = originBank.calculateBalance();

                if (currentBalanceOriginBank.compareTo(request.getTransference().getValue()) < 0) {
                        throw new OperationNotPermittedException("Saldo insuficiente no banco de origem");
                }

                Moviment movimentBancoDestino = new Moviment();
                movimentBancoDestino.setDescription("Transferência - ENTRADA");
                movimentBancoDestino.setDocumentType(getDocumentType("TRANSFERENCE"));
                movimentBancoDestino.setCustomerCompany(entry.getCustomerCompany());
                movimentBancoDestino.setMovimentDate(request.getTransference().getTransferDate());
                movimentBancoDestino.setSaida(BigDecimal.ZERO);
                movimentBancoDestino.setEntrada(request.getTransference().getValue());
                movimentBancoDestino.setNature(MovimentNature.IN);
                movimentBancoDestino.setBank(destinationBank);
                movimentBancoDestino.setAccountingEntry(entry);
                entry.getMoviments().add(movimentBancoDestino);

                Moviment movimentBancoSaida = new Moviment();
                movimentBancoSaida.setDescription("Transferência - SAÍDA");
                movimentBancoSaida.setDocumentType(getDocumentType("TRANSFERENCE"));
                movimentBancoSaida.setCustomerCompany(entry.getCustomerCompany());
                movimentBancoSaida.setMovimentDate(request.getTransference().getTransferDate());
                movimentBancoSaida.setSaida(request.getTransference().getValue());
                movimentBancoSaida.setEntrada(BigDecimal.ZERO);
                movimentBancoSaida.setNature(MovimentNature.OUT);
                movimentBancoSaida.setBank(originBank);
                movimentBancoSaida.setAccountingEntry(entry);
                entry.getMoviments().add(movimentBancoSaida);

                repository.save(entry);

                var transference = transferenceMapper.toEntity(request.getTransference(), originBank, destinationBank);
                transference.setAccountingEntry(entry);

                transferenceRepository.save(transference);

                entry.setTransference(transference);

                entry.setValue(request.getTransference().getValue());

                repository.save(entry);
        }

        private void saveAccountPayable(AccountingEntry entry, AccountingEntryRequest request) {
                var vendor = vendorRepository
                                .findById(Base64Converter.base64ToNumber(request.getAccountPayable().getVendorId()))
                                .orElseThrow(() -> new EntityNotFoundException("Fornecedor não encontrado"));

                var tax = taxRepository
                                .findById(Base64Converter.base64ToNumber(request.getAccountPayable().getTypeOfTax()))
                                .orElseThrow(() -> new EntityNotFoundException("Tipo de imposto não encontrado"));

                var group = subclasseRepository
                                .findById(Base64Converter.base64ToNumber(request.getAccountPayable().getGroupId()))
                                .orElseThrow(() -> new EntityNotFoundException("Grupo de conta não encontrado"));

                var subGroup = contaRepository
                                .findById(request.getAccountPayable().getSubGroupId() != null
                                                ? Base64Converter.base64ToNumber(
                                                                request.getAccountPayable().getSubGroupId())
                                                : 0L)
                                .orElse(null);

                var accountPayable = accountPayableMapper.toEntity(request.getAccountPayable(), vendor, tax, group,
                                subGroup);

                accountPayable.setAccountingEntry(entry);

                AccountPayableHistory history = new AccountPayableHistory();
                history.setIssueDate(LocalDate.now());
                history.setStatus(AccountPayableStatus.ABERTO);
                history.setValue(request.getAccountPayable().getTotalValue());
                history.setAccountPayable(accountPayable);

                accountPayable.getHistory().add(history);

                payableRepository.save(accountPayable);

                entry.setAccountPayable(accountPayable);

                entry.setValue(request.getAccountPayable().getTotalValue());

                repository.save(entry);
        }

        private void saveExpense(AccountingEntry entry, AccountingEntryRequest request) {
                var bank = bankRepository
                                .findById(Base64Converter.base64ToNumber(request.getExpense().getBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

                var tax = taxRepository.findById(Base64Converter.base64ToNumber(request.getExpense().getTaxId()))
                                .orElseThrow(() -> new EntityNotFoundException("Tipo de imposto não encontrado"));

                var group = subclasseRepository
                                .findById(Base64Converter.base64ToNumber(request.getExpense().getGroupId()))
                                .orElseThrow(() -> new EntityNotFoundException("Grupo de conta não encontrado"));

                var subGroup = contaRepository
                                .findById(request.getExpense().getSubGroupId() != null
                                                ? Base64Converter.base64ToNumber(
                                                                request.getExpense().getSubGroupId())
                                                : 0L)
                                .orElse(null);

                var expense = expenseMapper.toEntity(request.getExpense(), bank, tax, group, subGroup);

                expense.setAccountingEntry(entry);

                expenseRepository.save(expense);

                entry.setExpense(expense);

                entry.setValue(request.getExpense().getValue());

                if (!bank.getBankAcronym().equals("CASH")) {
                        BigDecimal currentBalance = bank.calculateBalance();

                        if (currentBalance.compareTo(request.getExpense().getValue()) < 0) {
                                throw new OperationNotPermittedException("Saldo insuficiente no banco");
                        }
                }

                Moviment moviment = new Moviment();
                moviment.setDescription(entry.getDescription());
                moviment.setDocumentType(getDocumentType(request.getType().name()));
                moviment.setCustomerCompany(entry.getCustomerCompany());
                moviment.setMovimentDate(entry.getExpense().getDate());
                moviment.setSaida(entry.getValue());
                moviment.setEntrada(BigDecimal.ZERO);
                moviment.setNature(MovimentNature.OUT);
                moviment.setBank(bank);
                moviment.setAccountingEntry(entry);

                entry.getMoviments().add(moviment);
                repository.save(entry);
        }

        private void saveRevenue(AccountingEntry entry, AccountingEntryRequest request) {
                var bank = bankRepository
                                .findById(Base64Converter.base64ToNumber(request.getRevenue().getBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

                var group = subclasseRepository
                                .findById(Base64Converter.base64ToNumber(request.getRevenue().getGroupId()))
                                .orElseThrow(() -> new EntityNotFoundException("Grupo de conta não encontrado"));

                var subGroup = contaRepository
                                .findById(request.getRevenue().getSubGroupId() != null
                                                ? Base64Converter.base64ToNumber(
                                                                request.getRevenue().getSubGroupId())
                                                : 0L)
                                .orElse(null);

                var revenue = revenueMapper.toEntity(request.getRevenue(), bank, group, subGroup);

                revenue.setAccountingEntry(entry);

                revenueRepository.save(revenue);

                entry.setRevenue(revenue);

                entry.setValue(request.getRevenue().getValue());

                Moviment moviment = new Moviment();
                moviment.setDescription(entry.getDescription());
                moviment.setDocumentType(getDocumentType(request.getType().name()));
                moviment.setCustomerCompany(entry.getCustomerCompany());
                moviment.setMovimentDate(entry.getRevenue().getDate());
                moviment.setSaida(BigDecimal.ZERO);
                moviment.setEntrada(entry.getValue());
                moviment.setNature(MovimentNature.IN);
                moviment.setBank(bank);
                moviment.setAccountingEntry(entry);

                entry.getMoviments().add(moviment);
                repository.save(entry);
        }

        @Transactional
        public void uploadDocument(MultipartFile file, String entryId, User user) throws IOException {
                if (file != null && !file.isEmpty()) {
                        var company = user.getCustomerCompany();

                        var entryToBeUpdated = repository.findById(Base64Converter.base64ToNumber(entryId))
                                        .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));

                        String fileName = file.getOriginalFilename();

                        Files.createDirectories(Paths.get(storagePath + "/empresas/emp"
                                        + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                        + "/lancamentos"));

                        String documentKey = storagePath + "/empresas/emp"
                                        + (company.getId() < 10 ? "0" + company.getId() : company.getId())
                                        + "/lancamentos/"
                                        + (entryToBeUpdated.getId() < 10 ? "0" + entryToBeUpdated.getId()
                                                        : entryToBeUpdated.getId())
                                        + fileName.replaceAll("/", "_");

                        Files.write(Paths.get(documentKey), file.getBytes());

                        entryToBeUpdated.setAttachmentFileKey(documentKey);
                        entryToBeUpdated.setFileName(fileName);
                        entryToBeUpdated.setHasDocumentAttached(true);

                        repository.save(entryToBeUpdated);
                } else {
                        throw new OperationNotPermittedException("Não foi selecionado nenhum documento para upload");
                }
        }

        public List<AccountingEntryResponse> getAccountingEntries(User user) {
                return repository.findByCustomerCompanyId(user.getCustomerCompany().getId()).stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public List<AccountingEntryResponse> getAccountingEntriesByType(User user, MovimentType type) {
                return repository.findByCustomerCompanyIdAndType(user.getCustomerCompany().getId(), type)
                                .stream().map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public List<AccountingEntryResponse> getAccountingEntriesByDateInterval(LocalDate start, LocalDate end,
                        User user) {
                return repository.findAllByDateInterval(start, end, user.getCustomerCompany().getId()).stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public List<AccountingEntryResponse> getAccountingEntriesByTypeAndDateInterval(LocalDate start, LocalDate end,
                        MovimentType type,
                        User user) {

                var list = switch (type) {
                        case TRANSFERENCE -> repository.findAllByTransferAndDateInterval(type, start, end,
                                        user.getCustomerCompany().getId());
                        case EXPENSE -> repository.findAllByExpenseAndDateInterval(type, start, end,
                                        user.getCustomerCompany().getId());
                        case REVENUE -> repository.findAllByRevenueAndDateInterval(type, start, end,
                                        user.getCustomerCompany().getId());
                        case ACCOUNT_PAYABLE -> repository.findAllByPayableAndDateInterval(type, start, end,
                                        user.getCustomerCompany().getId());
                };

                return list.stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public AccountingEntryResponse getOneEntry(User user, String entryId) {
                return repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(entryId),
                                                user.getCustomerCompany().getId())
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));
        }

        public AccountingEntry getAccountingEntryEntity(String entryId) {
                return repository.findById(Base64Converter.base64ToNumber(entryId))
                                .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));
        }

        public byte[] downloadAttachment(String attachmentFileKey) throws IOException {
                return FileUtils.readFileFromLocation(attachmentFileKey);
        }

        public byte[] exportAccountingEntries(List<AccountingEntryResponse> entriesResponse, MovimentType type)
                        throws JRException {
                JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(entriesResponse);

                Map<String, Object> parameters = new HashMap<>();
                parameters.put("listData", dataSource);

                InputStream reportStream = getClass().getResourceAsStream(getJrxmlPath(type));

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

        private String getJrxmlPath(MovimentType type) {
                return switch (type) {
                        case ACCOUNT_PAYABLE -> "/jrxml/accountPayable.jrxml";
                        case EXPENSE -> "/jrxml/expense.jrxml";
                        case REVENUE -> "/jrxml/revenue.jrxml";
                        case TRANSFERENCE -> "/jrxml/transference.jrxml";
                        default -> throw new IllegalArgumentException("Tipo de lançamento inválido: " + type);
                };
        }

        public void updateAccountingEntry(AccountingEntryRequest request, String entryId, User user) {
                var entryToBeUpdated = repository.findById(Base64Converter.base64ToNumber(entryId))
                                .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));

                entryToBeUpdated.setDescription(request.getDescription());

                if (entryToBeUpdated.getType().equals(MovimentType.TRANSFERENCE)) {
                        // updateTransference(entryToBeUpdated, request);
                } else if (entryToBeUpdated.getType().equals(MovimentType.ACCOUNT_PAYABLE)) {
                        updateAccountPayable(entryToBeUpdated, request);
                } else if (entryToBeUpdated.getType().equals(MovimentType.EXPENSE)) {
                        updateExpense(entryToBeUpdated, request);
                } else if (entryToBeUpdated.getType().equals(MovimentType.REVENUE)) {
                        updateRevenue(entryToBeUpdated, request);
                }
        }

        private void updateExpense(AccountingEntry entryToBeUpdated, AccountingEntryRequest request) {
                var expense = expenseRepository.findById(entryToBeUpdated.getExpense().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Despesa não encontrada"));

                var bank = bankRepository
                                .findById(Base64Converter.base64ToNumber(request.getExpense().getBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

                var tax = taxRepository.findById(Base64Converter.base64ToNumber(request.getExpense().getTaxId()))
                                .orElseThrow(() -> new EntityNotFoundException("Tipo de imposto não encontrado"));

                var group = subclasseRepository
                                .findById(Base64Converter.base64ToNumber(request.getExpense().getGroupId()))
                                .orElseThrow(() -> new EntityNotFoundException("Grupo de conta não encontrado"));

                var subGroup = contaRepository
                                .findById(request.getExpense().getSubGroupId() != null
                                                ? Base64Converter.base64ToNumber(
                                                                request.getExpense().getSubGroupId())
                                                : 0L)
                                .orElse(null);

                expenseMapper.updateEntity(expense, request.getExpense(), bank, tax, group, subGroup);

                expenseRepository.save(expense);

                repository.save(entryToBeUpdated);

        }

        private void updateRevenue(AccountingEntry entryToBeUpdated, AccountingEntryRequest request) {
                var revenue = revenueRepository.findById(entryToBeUpdated.getRevenue().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Receita não encontrada"));

                var bank = bankRepository
                                .findById(Base64Converter.base64ToNumber(request.getRevenue().getBankId()))
                                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

                var group = subclasseRepository
                                .findById(Base64Converter.base64ToNumber(request.getRevenue().getGroupId()))
                                .orElseThrow(() -> new EntityNotFoundException("Grupo de conta não encontrado"));

                var subGroup = contaRepository
                                .findById(request.getRevenue().getSubGroupId() != null
                                                ? Base64Converter.base64ToNumber(
                                                                request.getRevenue().getSubGroupId())
                                                : 0L)
                                .orElse(null);

                revenueMapper.updateEntity(revenue, request.getRevenue(), bank, group, subGroup);

                revenueRepository.save(revenue);

                repository.save(entryToBeUpdated);
        }

        private void updateAccountPayable(AccountingEntry entryToBeUpdated, AccountingEntryRequest request) {
                var accountPayable = payableRepository.findById(entryToBeUpdated.getAccountPayable().getId())
                                .orElseThrow(() -> new EntityNotFoundException("Conta a pagar não encontrada"));

                var vendor = vendorRepository
                                .findById(Base64Converter.base64ToNumber(request.getAccountPayable().getVendorId()))
                                .orElseThrow(() -> new EntityNotFoundException("Fornecedor não encontrado"));

                var tax = taxRepository
                                .findById(Base64Converter.base64ToNumber(request.getAccountPayable().getTypeOfTax()))
                                .orElseThrow(() -> new EntityNotFoundException("Tipo de imposto não encontrado"));

                var group = subclasseRepository
                                .findById(Base64Converter.base64ToNumber(request.getAccountPayable().getGroupId()))
                                .orElseThrow(() -> new EntityNotFoundException("Grupo de conta não encontrado"));

                var subGroup = contaRepository
                                .findById(request.getAccountPayable().getSubGroupId() != null
                                                ? Base64Converter.base64ToNumber(
                                                                request.getAccountPayable().getSubGroupId())
                                                : 0L)
                                .orElse(null);

                accountPayableMapper.updateEntity(accountPayable, request.getAccountPayable(), vendor, tax, group,
                                subGroup);

                payableRepository.save(accountPayable);

                entryToBeUpdated.setValue(request.getAccountPayable().getTotalValue());

                repository.save(entryToBeUpdated);
        }

        @Transactional
        public void deleteAccountingEntry(String entryId) {
                AccountingEntry accountingEntry = repository.findById(Base64Converter.base64ToNumber(entryId))
                                .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));
                repository.delete(accountingEntry);

                if (accountingEntry.getHasDocumentAttached()) {
                        try {
                                Files.deleteIfExists(Paths.get(accountingEntry.getAttachmentFileKey()));
                        } catch (IOException e) {
                                throw new OperationNotPermittedException("Erro ao deletar documento anexado");
                        }
                }

        }

        private com.libera.app.moviment.DocumentType getDocumentType(String movimentType) {
                return com.libera.app.moviment.DocumentType.valueOf(movimentType);
        }

        public List<AccountingEntryResponse> getAccountingEntriesByCompanyId(String companyId) {
                return repository.findByCustomerCompanyId(Base64Converter.base64ToNumber(companyId)).stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public List<AccountingEntryResponse> getAccountingEntriesByCompanyIdByType(String companyId,
                        MovimentType type) {
                return repository.findByCustomerCompanyIdAndType(Base64Converter.base64ToNumber(companyId), type)
                                .stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public List<AccountingEntryResponse> getAccountingEntriesByCompanyIdByDateInterval(LocalDate start,
                        LocalDate end, String companyId) {
                return repository.findAllByDateInterval(start, end, Base64Converter.base64ToNumber(companyId)).stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public List<AccountingEntryResponse> getAccountingEntriesByCompanyIdByTypeAndDateInterval(LocalDate start,
                        LocalDate end,
                        MovimentType type, String companyId) {
                var list = switch (type) {
                        case TRANSFERENCE -> repository.findAllByTransferAndDateInterval(type, start, end,
                                        Base64Converter.base64ToNumber(companyId));
                        case EXPENSE -> repository.findAllByExpenseAndDateInterval(type, start, end,
                                        Base64Converter.base64ToNumber(companyId));
                        case REVENUE -> repository.findAllByRevenueAndDateInterval(type, start, end,
                                        Base64Converter.base64ToNumber(companyId));
                        case ACCOUNT_PAYABLE -> repository.findAllByPayableAndDateInterval(type, start, end,
                                        Base64Converter.base64ToNumber(companyId));
                };

                return list.stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        @Transactional
        public void createAccountPayableHistory(AccountPayableHistoryRequest request, String entryId,
                        User user) {
                var accountingEntry = repository.findById(Base64Converter.base64ToNumber(entryId))
                                .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));
                var bank = bankRepository
                                .findById( request.getBankId() != null ? Base64Converter.base64ToNumber(request.getBankId()) : 0L).orElse(null);

                if (request.getStatus().equals(AccountPayableStatus.PARCELADO)
                                || request.getStatus().equals(AccountPayableStatus.PAGO)) {
                        if (request.getBankId() == null || request.getBankId().isEmpty()) {
                                throw new OperationNotPermittedException("Selecione a saída do dinheiro");
                        }
                }

                var accountPayable = accountingEntry.getAccountPayable();
                var history = historyMapper.toEntity(request, bank);
                history.setAccountPayable(accountPayable);

                if (history.getStatus().equals(AccountPayableStatus.PARCELADO)) {
                        accountPayable.getHistory().add(history);
                        accountPayable.setStatus(request.getStatus());

                        payableRepository.save(accountPayable);

                        BigDecimal sum = BigDecimal.ZERO;

                        for (AccountPayableHistory _history_ : accountPayable.getHistory()) {
                                if (_history_.getStatus().equals(AccountPayableStatus.PARCELADO)) {
                                        sum = sum.add(_history_.getValue());
                                }
                        }

                        if (sum.compareTo(accountPayable.getTotalValue()) == 0) {
                                AccountPayableHistory newHistory = new AccountPayableHistory();
                                newHistory.setIssueDate(LocalDate.now());
                                newHistory.setStatus(AccountPayableStatus.PAGO);
                                newHistory.setValue(accountPayable.getTotalValue());
                                newHistory.setAccountPayable(accountPayable);

                                accountPayable.getHistory().add(newHistory);
                                accountPayable.setStatus(AccountPayableStatus.PAGO);

                                payableRepository.save(accountPayable);
                        } else if (sum.compareTo(accountPayable.getTotalValue()) == 1) {
                                throw new OperationNotPermittedException(
                                                "O total das parcelas não pode ser maior que o total da conta a pagar");
                        }

                        Moviment moviment = new Moviment();
                        moviment.setDescription(accountingEntry.getDescription());
                        moviment.setDocumentType(DocumentType.EXPENSE);
                        moviment.setMovimentDate(request.getIssueDate());
                        moviment.setCustomerCompany(accountingEntry.getCustomerCompany());
                        moviment.setSaida(history.getValue());
                        moviment.setEntrada(BigDecimal.ZERO);
                        moviment.setNature(MovimentNature.OUT);
                        moviment.setBank(bank);
                        moviment.setAccountingEntry(accountingEntry);

                        accountingEntry.getMoviments().add(moviment);

                        repository.save(accountingEntry);

                } else {
                        accountPayable.getHistory().add(history);
                        accountPayable.setStatus(request.getStatus());
                        payableRepository.save(accountPayable);

                        if (history.getStatus().equals(AccountPayableStatus.PAGO)) {
                                Moviment moviment = new Moviment();
                                moviment.setDescription(accountingEntry.getDescription());
                                moviment.setDocumentType(DocumentType.EXPENSE);
                                moviment.setMovimentDate(accountingEntry.getExpense().getDate());
                                moviment.setCustomerCompany(accountingEntry.getCustomerCompany());
                                moviment.setSaida(history.getValue());
                                moviment.setEntrada(BigDecimal.ZERO);
                                moviment.setNature(MovimentNature.OUT);
                                moviment.setBank(bank);
                                moviment.setAccountingEntry(accountingEntry);

                                accountingEntry.getMoviments().add(moviment);

                                repository.save(accountingEntry);
                        }
                }

        }

        public List<AccountingEntryResponse> getAccountingEntriesByTypeAndStatus(AccountPayableStatus status,
                        MovimentType type,
                        User user) {
                return repository.findAllByTypeAndStatus(type, status,
                                user.getCustomerCompany().getId()).stream()
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .toList();
        }

        public BigDecimal getTotalReceita(User user) {
                return repository.getTotalReceita(user.getCustomerCompany().getId());
        }

        public BigDecimal getTotalRetention(User user) {
                return repository.getTotalRetention(user.getCustomerCompany().getId());
        }

        public BigDecimal getTotalDespesa(User user) {
                var totalDespesa = repository.getTotalDespesa(user.getCustomerCompany().getId());
                var sumPaidAndInstallment = repository
                                .sumPaidAndInstallmentByCompany(user.getCustomerCompany().getId());

                var totalExpense = (totalDespesa != null ? totalDespesa : BigDecimal.ZERO)
                                .add(sumPaidAndInstallment != null ? sumPaidAndInstallment : BigDecimal.ZERO);
                return totalExpense;
        }

        public AccountingEntryResponse getOneEntryAdmin(String companyId, String entryId) {
                return repository
                                .findByIdAndCustomerCompanyId(Base64Converter.base64ToNumber(entryId),
                                                Base64Converter.base64ToNumber(companyId))
                                .map(entry -> mapper.toResponse(entry,
                                                accountPayableMapper, expenseMapper, revenueMapper, transferenceMapper,
                                                historyMapper, bankMapper))
                                .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));
        }

}
