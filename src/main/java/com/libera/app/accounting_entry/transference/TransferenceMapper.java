package com.libera.app.accounting_entry.transference;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;

@Service
public class TransferenceMapper {

    public Transference toEntity(TransferenceRequest request, Bank originBank, Bank destinationBank) {
        return Transference.builder()
                .originBank(originBank)
                .destinationBank(destinationBank)
                .transferDate(request.getTransferDate())
                .value(request.getValue())
                .build();
    }

}
