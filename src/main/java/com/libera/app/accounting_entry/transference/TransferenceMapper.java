package com.libera.app.accounting_entry.transference;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.Util;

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

    public TransferenceResponse toResponse(Transference transference) {
        return TransferenceResponse.builder()
                .id(Base64Converter.numberToBase64(transference.getId()))
                .originBankAcronym(transference.getOriginBank()
                        .getBankAcronym())
                .originBankNameAndNumber(transference.getOriginBank().getBankAcronym().equals("CASH") ? Util.getBancoNome("CASH")
                        : Util.getBancoNome(transference.getOriginBank().getBankAcronym()) + " - " + transference.getOriginBank().getNumber())
                .destinationBankAcronym(transference.getDestinationBank()
                        .getBankAcronym())
                .destinationBankNameAndNumber(transference.getDestinationBank().getBankAcronym().equals("CASH") ? Util.getBancoNome("CASH")
                        : Util.getBancoNome(transference.getDestinationBank().getBankAcronym()) + " - " + transference.getDestinationBank().getNumber())
                .transferDate(transference.getTransferDate()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .value(transference.getValue())
                .build();
    }

}
