package com.libera.app.bank;

import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BankService {

    private final BankRepository bankRepository;
    private final BankMapper bankMapper;

    @Transactional
    public String createAccount(BankRequest request, User user) {
        Bank bank = bankMapper.toEntity(request, user.getCustomerCompany());
        return Base64Converter.numberToBase64(bankRepository.save(bank).getId());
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
