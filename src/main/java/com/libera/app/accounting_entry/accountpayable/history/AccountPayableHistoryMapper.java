package com.libera.app.accounting_entry.accountpayable.history;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.bank.BankMapper;

@Service
public class AccountPayableHistoryMapper {

    public AccountPayableHistoryResponse toResponse(AccountPayableHistory history, BankMapper mapper) {
        return AccountPayableHistoryResponse.builder()
                .status(history.getStatus())
                .issueDate(history.getIssueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .value(history.getValue())
                .bank(history.getBank() != null ? mapper.toResponse(history.getBank()) : null)
                .build();
    }

    public AccountPayableHistory toEntity(AccountPayableHistoryRequest request, Bank bank) {
        return AccountPayableHistory.builder()
                .status(request.getStatus())
                .issueDate(request.getIssueDate())
                .value(request.getValue())
                .bank(bank)
                .build();
    }
}
