package com.libera.app.accounting_entry.revenue;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;

@Service
public class RevenueMapper {

    public Revenue toEntity(RevenueRequest request, Bank bank) {
        return Revenue.builder()
                .bank(bank)
                .value(request.getValue())
                .date(request.getDate())
                .build();
    }

}
