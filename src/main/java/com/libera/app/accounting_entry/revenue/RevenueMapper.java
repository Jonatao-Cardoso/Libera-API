package com.libera.app.accounting_entry.revenue;

import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import com.libera.app.bank.Bank;
import com.libera.app.conta.Conta;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.utils.Base64Converter;
import com.libera.app.utils.Util;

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

    public RevenueResponse toResponse(Revenue revenue) {
        return RevenueResponse.builder()
                .id(Base64Converter.numberToBase64(revenue.getId()))
                .bankId(Base64Converter.numberToBase64(revenue.getBank().getId()))
                .groupId(Base64Converter.numberToBase64(revenue.getGroup().getId()))
                .subgroupId(revenue.getSubgroup() != null ? Base64Converter.numberToBase64(revenue.getSubgroup().getId()) : null)
                .groupCode(revenue.getGroup().getCodigo())
                .groupDescription(revenue.getGroup().getDescricao())
                .subgroupCode(revenue.getSubgroup() != null ? revenue.getSubgroup().getCodigo() : null)
                .subgroupDescription(revenue.getSubgroup() != null ? revenue.getSubgroup().getNome() : null)
                .bankAcronym(revenue.getBank().getBankAcronym())
                .bankNameAndNumber(revenue.getBank().getBankAcronym().equals("CASH") ? Util.getBancoNome("CASH")
                        : Util.getBancoNome(revenue.getBank().getBankAcronym()) + " - " + revenue.getBank().getNumber())
                .groupName(revenue.getGroup().getCodigo() + " " + revenue.getGroup().getDescricao())
                .subgroupName(revenue.getSubgroup() != null ? revenue.getSubgroup().getCodigo() + " " + revenue.getSubgroup().getNome() : "Não informado")
                .value(revenue.getValue())
                .date(revenue.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .build();
    }

    public void updateEntity(Revenue revenue, RevenueRequest request, Bank bank, Subclasse group, Conta subgroup) {
        revenue.setGroup(group);
        revenue.setSubgroup(subgroup);
        revenue.setDate(request.getDate());
    }

}
