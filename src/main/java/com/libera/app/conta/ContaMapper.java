package com.libera.app.conta;

import com.libera.app.utils.Base64Converter;

public class ContaMapper {

    public static ContaResponse toContaResponse(Conta conta) {
        return ContaResponse.builder()
                .id(Base64Converter.numberToBase64(conta.getId()))
                .contaPaiId(conta.getContaPai() == null ? null : Base64Converter.numberToBase64(conta.getContaPai().getId()))
                .contaPaiCodigo(conta.getContaPai() == null ? null : conta.getContaPai().getCodigo())
                .contaPaiNome(conta.getContaPai() == null ? null : conta.getContaPai().getNome())
                .codigo(conta.getCodigo())
                .defaultAccount(conta.getDefaultAccount() == null ? true : conta.getDefaultAccount())
                .nome(conta.getNome())
                .subClasseCodigo(conta.getSubclasse().getCodigo())
                .subClasseDescricao(conta.getSubclasse().getDescricao())
                .subClasseId(Base64Converter.numberToBase64(conta.getSubclasse().getId()))
                .build();
    }

    public static Conta toConta(ContaRequest contaRequest) {
        return Conta.builder()
                .codigo(contaRequest.getCodigo())
                .codigoPrimavera("???")
                .nome(contaRequest.getNome())
                .defaultAccount(false)
                .build();
    }
}
