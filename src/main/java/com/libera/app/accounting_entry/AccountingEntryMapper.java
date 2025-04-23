package com.libera.app.accounting_entry;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.libera.app.accounting_entry.accountpayable.AccountPayableMapper;
import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistoryMapper;
import com.libera.app.accounting_entry.expense.ExpenseMapper;
import com.libera.app.accounting_entry.revenue.RevenueMapper;
import com.libera.app.accounting_entry.transference.TransferenceMapper;
import com.libera.app.bank.BankMapper;
import com.libera.app.customer.company.CustomerCompany;
import com.libera.app.utils.Base64Converter;

@Service
public class AccountingEntryMapper {

        public AccountingEntry toEntity(AccountingEntryRequest request, CustomerCompany company) {
                return AccountingEntry.builder()
                                .type(request.getType())
                                .description(request.getDescription())
                                .customerCompany(company)
                                .hasDocumentAttached(false)
                                .moviments(new ArrayList<>())
                                .build();
        }

        public AccountingEntryResponse toResponse(AccountingEntry entity, AccountPayableMapper accountPayableMapper,
                        ExpenseMapper expenseMapper, RevenueMapper revenueMapper,
                        TransferenceMapper transferenceMapper, AccountPayableHistoryMapper historyMapper, BankMapper bankMapper) {
                return AccountingEntryResponse.builder()
                                .id(Base64Converter.numberToBase64(entity.getId()))
                                .idLong(entity.getId())
                                .description(entity.getDescription())
                                .value(entity.getValue())
                                .fileName(entity.getFileName())
                                .hasDocumentAttached(entity.getHasDocumentAttached())
                                .type(entity.getType())
                                .date(entity.getDataCriacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                                .accountPayable(
                                                entity.getAccountPayable() != null
                                                                ? accountPayableMapper
                                                                                .toResponse(entity.getAccountPayable(),
                                                                                                historyMapper, bankMapper)
                                                                : null)
                                .expense(entity.getExpense() != null ? expenseMapper.toResponse(entity.getExpense())
                                                : null)
                                .revenue(entity.getRevenue() != null ? revenueMapper.toResponse(entity.getRevenue())
                                                : null)
                                .transference(entity.getTransference() != null
                                                ? transferenceMapper.toResponse(entity.getTransference())
                                                : null)
                                .build();
        }
}
