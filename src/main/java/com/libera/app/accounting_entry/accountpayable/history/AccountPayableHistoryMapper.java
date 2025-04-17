package com.libera.app.accounting_entry.accountpayable.history;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

@Service
public class AccountPayableHistoryMapper {

    public AccountPayableHistoryResponse toResponse(AccountPayableHistory history) {
        return AccountPayableHistoryResponse.builder()
                .status(history.getStatus())
                .issueDate(history.getIssueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .value(history.getValue())
                .build();
    }

    public AccountPayableHistory toEntity(AccountPayableHistoryRequest request) {
        return AccountPayableHistory.builder()
                .status(request.getStatus())
                .issueDate(request.getIssueDate())
                .value(request.getValue())
                .build();
    }
}
