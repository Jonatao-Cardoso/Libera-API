package com.libera.app.accounting_entry.revenue;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;

@Service
public class RevenueMapper {

    public Revenue toEntity(RevenueRequest request, Bank bank, Subclasse group, Conta subgroup) {
        return Revenue.builder()
                .bank(bank)
                .subgroup(subgroup)
                .group(group)
                .value(request.getValue())
                .date(request.getDate())
                .build();
    }

}
