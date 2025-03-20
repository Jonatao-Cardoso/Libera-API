package com.libera.app.accounting_entry.accountpayable;

import org.springframework.stereotype.Service;

import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;
import com.libera.app.vendor.Vendor;

@Service
public class AccountPayableMapper {

    public AccountPayable toEntity(AccountPayableRequest request, Vendor vendor, Tax tax, Subclasse group, Conta subgroup ) {
        return AccountPayable.builder()
                .vendor(vendor)
                .subgroup(subgroup)
                .group(group)
                .issueDate(request.getIssueDate())
                .dueDate(request.getDueDate())
                .retention(request.getRetention())
                .retentionValue(request.getRetentionValue())
                .taxValue(request.getTaxValue())
                .totalValue(request.getTotalValue())
                .discount(request.getDiscount())
                .typeOfTax(tax)
                .documentType(request.getDocumentType())
                .build();
    }
}
