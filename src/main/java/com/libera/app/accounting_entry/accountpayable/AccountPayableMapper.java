package com.libera.app.accounting_entry.accountpayable;

import org.springframework.stereotype.Service;

import com.libera.app.vendor.Vendor;

@Service
public class AccountPayableMapper {

    public AccountPayable toEntity(AccountPayableRequest request, Vendor vendor) {
        return AccountPayable.builder()
                .vendor(vendor)
                .issueDate(request.getIssueDate())
                .dueDate(request.getDueDate())
                .retention(request.getRetention())
                .retentionValue(request.getRetentionValue())
                .taxValue(request.getTaxValue())
                .totalValue(request.getTotalValue())
                .discount(request.getDiscount())
                .typeOfTax(request.getTypeOfTax())
                .documentType(request.getDocumentType())
                .build();
    }
}
