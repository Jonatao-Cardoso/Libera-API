package com.libera.app.bank;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.moviment.Moviment;
import com.libera.app.moviment.MovimentNature;
import com.libera.app.moviment.MovimentRepository;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BankService {

    private final BankRepository bankRepository;
    private final BankMapper bankMapper;
    private final MovimentRepository movimentRepository;

    @Transactional
    public String createAccount(BankRequest request, User user) {
        Bank bank = bankMapper.toEntity(request, user.getCustomerCompany());
        bankRepository.save(bank);

        Moviment moviment = new Moviment();
        moviment.setDescription("Saldo Inicial");
        moviment.setDocumentType(getDocumentType("SALDO_INICIAL"));
        moviment.setCustomerCompany(user.getCustomerCompany());
        moviment.setSaida(BigDecimal.ZERO);
        moviment.setEntrada(request.getOpeningBalance());
        moviment.setNature(MovimentNature.IN);
        moviment.setBank(bank);

        movimentRepository.save(moviment);
       
        bankRepository.save(bank);
        return Base64Converter.numberToBase64(bank.getId());
    }

    private com.libera.app.moviment.DocumentType getDocumentType(String movimentType) {
        return com.libera.app.moviment.DocumentType.valueOf(movimentType);
    }

    public List<BankResponse> getAccounts(User user) {
        return bankRepository.findAllByCustomerCompanyId(user.getCustomerCompany().getId()).stream()
                .map(bankMapper::toResponse)
                .toList();
    }

    public BankResponse getAccount(String bankId) {
        return bankRepository.findById(Base64Converter.base64ToNumber(bankId))
                .map(bankMapper::toResponse)
                .orElseThrow();
    }

    @Transactional
    public void updateAccount(String bankId, BankRequest request) {
        Bank bank = bankRepository.findById(Base64Converter.base64ToNumber(bankId))
                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));
        bankMapper.updateEntity(bank, request);

        bankRepository.save(bank);
    }

    @Transactional
    public void deleteAccount(String bankId) {
        Bank bank = bankRepository.findById(Base64Converter.base64ToNumber(bankId))
                .orElseThrow(() -> new EntityNotFoundException("Banco não encontrado"));

        bankRepository.delete(bank);
    }

    public List<BankResponse> getAccountsBankOnly(User user) {
        return bankRepository.findAllByCustomerCompanyIdAndType(user.getCustomerCompany().getId(), BankType.BANK)
                .stream()
                .map(bankMapper::toResponse)
                .toList();
    }

    public List<BankResponse> getAccountsByCompany(String companyId) {
        return bankRepository.findAllByCustomerCompanyId(Base64Converter.base64ToNumber(companyId)).stream()
                .map(bankMapper::toResponse)
                .toList();
    }

}
