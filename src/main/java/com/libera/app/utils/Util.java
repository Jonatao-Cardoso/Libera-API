package com.libera.app.utils;

import java.util.HashMap;
import java.util.Map;

public class Util {

    private static final Map<String, String> BANCOS = bancoMap();

    public static Map<String, String> bancoMap() {
        Map<String, String> bancos = new HashMap<>();
        bancos.put("CASH", "Caixa Geral");
        bancos.put("BAI", "Banco Angolano de Investimento");
        bancos.put("BIC", "Banco BIC");
        bancos.put("YETU", "Banco Yetu");
        bancos.put("SOL", "Banco Sol");
        bancos.put("BNI", "Banco de Negócios Internacional");
        bancos.put("BDA", "Banco de Desenvolvimento de Angola");
        bancos.put("BCA", "Banco Comercial Angolano, S.A");
        bancos.put("BCH", "Banco Comercial do Huambo");
        bancos.put("BFA", "Banco de Fomento Angola");
        bancos.put("BPC", "Banco de Poupança e Crédito");
        bancos.put("BE", "Banco Económico");
        bancos.put("BRK", "Banco Regional do Keve");
        bancos.put("BIR", "Banco de Investimento Rural");
        bancos.put("BMA", "Banco Millennium Atlântico");
        bancos.put("BCS", "Banco de Crédito do Sul, S.A.");
        bancos.put("VTB", "Banco VTB África S.A.");
        bancos.put("FNB", "Finibanco Angola, S.A");
        bancos.put("SBA", "Standard Bank Angola");
        bancos.put("BCGA", "Banco Caixa Geral Angola");
        bancos.put("BOCLB", "Banco da China Lda - Sucursal de Luanda");
        bancos.put("BVB", "Banco Valor S.A");
        bancos.put("BPG", "Banco Prestígio");
        bancos.put("BMF", "Banco BAI Micro Finanças S.A.");
        bancos.put("BCI", "Banco de Comércio e Indústria");
        return bancos;
    }

    public static String getBancoNome(String sigla) {
        return BANCOS.getOrDefault(sigla, "Sigla não encontrada");
    }

}
