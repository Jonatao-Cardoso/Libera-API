package com.libera.app.accounting_entry.transference;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransferenceResponse {
    private String id;
    private String originBankAcronym;
    private String originBankNameAndNumber;
    private String destinationBankAcronym;
    private String destinationBankNameAndNumber;
    private String transferDate;
    private BigDecimal value;
}
