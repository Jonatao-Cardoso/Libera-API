package com.libera.app.accounting_entry.accountpayable;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.libera.app.accounting_entry.accountpayable.history.AccountPayableHistoryMapper;
import com.libera.app.bank.BankMapper;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.tax.Tax;
import com.libera.app.utils.Base64Converter;
import com.libera.app.vendor.Vendor;

@Service
public class AccountPayableMapper {

        public AccountPayable toEntity(AccountPayableRequest request, Vendor vendor, Tax tax, Subclasse group,
                        Conta subgroup) {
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
                                .history(new ArrayList<>())
                                .status(AccountPayableStatus.ABERTO)
                                .build();
        }

        public AccountPayableResponse toResponse(AccountPayable accountPayable,
                        AccountPayableHistoryMapper historyMapper, BankMapper bankMapper) {
                return AccountPayableResponse.builder()
                                .id(Base64Converter.numberToBase64(accountPayable.getId()))
                                .groupId(Base64Converter.numberToBase64(accountPayable.getGroup().getId()))
                                .subgroupId(accountPayable.getSubgroup() != null
                                                ? Base64Converter.numberToBase64(accountPayable.getSubgroup().getId())
                                                : null)
                                .vendorId(Base64Converter.numberToBase64(accountPayable.getVendor().getId()))
                                .typeOfTaxId(Base64Converter.numberToBase64(accountPayable.getTypeOfTax().getId()))
                                .groupCode(accountPayable.getGroup()
                                                .getCodigo())
                                .groupDescription(accountPayable.getGroup()
                                                .getDescricao())
                                .subgroupCode(accountPayable.getSubgroup() == null ? null
                                                : accountPayable.getSubgroup()
                                                                .getCodigo())
                                .subgroupDescription(accountPayable.getSubgroup() == null ? null
                                                : accountPayable.getSubgroup()
                                                                .getNome())
                                .groupName(accountPayable.getGroup().getCodigo() + " " + accountPayable.getGroup().getDescricao())
                                .subgroupName(accountPayable.getSubgroup() != null ? accountPayable.getSubgroup().getCodigo() + " "
                                                + accountPayable.getSubgroup().getNome() : "Não informado")
                                .vendorName(accountPayable.getVendor()
                                                .getName())
                                .typeOfTax(accountPayable.getTypeOfTax()
                                                .getMencao())
                                .issueDate(accountPayable.getIssueDate()
                                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                                .dueDate(accountPayable.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                                .retention(accountPayable.getRetention())
                                .retentionValue(accountPayable.getRetentionValue())
                                .taxValue(accountPayable.getTaxValue())
                                .totalValue(accountPayable.getTotalValue())
                                .discount(accountPayable.getDiscount())
                                .documentType(accountPayable.getDocumentType())
                                .status(accountPayable.getStatus())
                                .statusText(accountPayable.getStatus().equals(AccountPayableStatus.ABERTO) ? "Aberto"
                                                : accountPayable.getStatus().equals(AccountPayableStatus.PAGO) ? "Pago"
                                                                : accountPayable.getStatus().equals(AccountPayableStatus.ANULADO) ? "Anulado"
                                                                                : "Parcelado")
                                .history(accountPayable.getHistory()
                                                .stream()
                                                .map((history) -> historyMapper.toResponse(history, bankMapper))
                                                .toList())
                                .build();
        }

        public void updateEntity(AccountPayable accountPayable, AccountPayableRequest request, Vendor vendor, Tax tax,
                        Subclasse group, Conta subgroup) {
                accountPayable.setVendor(vendor);
                accountPayable.setSubgroup(subgroup);
                accountPayable.setGroup(group);
                accountPayable.setIssueDate(request.getIssueDate());
                accountPayable.setDueDate(request.getDueDate());
                accountPayable.setRetention(request.getRetention());
                accountPayable.setRetentionValue(request.getRetentionValue());
                accountPayable.setTaxValue(request.getTaxValue());
                accountPayable.setTotalValue(request.getTotalValue());
                accountPayable.setDiscount(request.getDiscount());
                accountPayable.setTypeOfTax(tax);
                accountPayable.setDocumentType(request.getDocumentType());
        }
}
