package com.libera.app.utils;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.libera.app.classe.Classe;
import com.libera.app.classe.ClasseRepository;
import com.libera.app.conta.Conta;
import com.libera.app.conta.ContaRepository;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.subclasse.SubclasseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InicializarBaseDeDados {

        private final ClasseRepository classeRepository;
        private final SubclasseRepository subclasseRepository;
        private final ContaRepository contaRepository;

        public void criarPlanoDeContas() {
                criarClasses();
                criarSubclasses();
                criarContas();
                // criarSubcontas();
        }

        private void criarClasses() {
                if (classeRepository.findAll().isEmpty()) {
                        classeRepository.saveAll(Arrays.asList(
                                        Classe.builder().codigo("1").nome("Receita/Faturamento")
                                                        .build(),
                                        Classe.builder().codigo("2").nome("Custos Variáveis").build(),
                                        Classe.builder().codigo("3").nome("Despesas Fixas").build(),
                                        Classe.builder().codigo("4").nome("Investimentos").build(),
                                        Classe.builder().codigo("5").nome("Investimentos em bens materiais").build(),
                                        Classe.builder().codigo("6")
                                                        .nome("Investimentos em Desenvolvimento Empresarial")
                                                        .build(),
                                        Classe.builder().codigo("7").nome("Movimentações não Operacionais").build(),
                                        Classe.builder().codigo("10").nome("Acertos do Caixa").build()));
                }

        }

        private void criarSubclasses() {
                if (subclasseRepository.findAll().isEmpty()) {
                        subclasseRepository.saveAll(Arrays.asList(Subclasse.builder()
                                        .codigo("1.1")
                                        .descricao("Venda de Mercadoria")
                                        .classe(classeRepository.findById(1L).get())
                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("1.2")
                                                        .descricao("Prestações de Serviços")
                                                        .classe(classeRepository.findById(1L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("1.3")
                                                        .descricao("Outras Receitas")
                                                        .classe(classeRepository.findById(1L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("2.1")
                                                        .descricao("Custo da mercadoria")
                                                        .classe(classeRepository.findById(2L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("2.2")
                                                        .descricao("Custo com o serviço")
                                                        .classe(classeRepository.findById(2L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("2.3")
                                                        .descricao("Impostos")
                                                        .classe(classeRepository.findById(2L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("2.4")
                                                        .descricao("Mão de obra")
                                                        .classe(classeRepository.findById(2L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("2.5")
                                                        .descricao("Transporte")
                                                        .classe(classeRepository.findById(2L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("2.6")
                                                        .descricao("Outros custos variaveis")
                                                        .classe(classeRepository.findById(2L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("3.1")
                                                        .descricao("Despesas financeiras")
                                                        .classe(classeRepository.findById(3L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("3.2")
                                                        .descricao("Despesas administrativas")
                                                        .classe(classeRepository.findById(3L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("3.3")
                                                        .descricao("Despesas com pessoal")
                                                        .classe(classeRepository.findById(3L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("3.4")
                                                        .descricao("Despesas com materiais e equipamentos")
                                                        .classe(classeRepository.findById(3L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("3.5")
                                                        .descricao("Despesas com veículos")
                                                        .classe(classeRepository.findById(3L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.1")
                                                        .descricao("Investimentos gerais")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.2")
                                                        .descricao("Papelaria (folder, cartão visitas, etc.)")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.3")
                                                        .descricao("Site / Internet")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.4")
                                                        .descricao("Mídias / Propaganda")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.5")
                                                        .descricao("Realização eventos")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.6")
                                                        .descricao("Prestadores de serviços de marketing")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("4.7")
                                                        .descricao("Outros investimentos em marketing")
                                                        .classe(classeRepository.findById(4L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("5.1")
                                                        .descricao("Compra de equipamentos de informática")
                                                        .classe(classeRepository.findById(5L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("5.2")
                                                        .descricao("Reformas / Estrutura")
                                                        .classe(classeRepository.findById(5L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("5.3")
                                                        .descricao("Mobiliário")
                                                        .classe(classeRepository.findById(5L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("5.4")
                                                        .descricao("Compra de veículos")
                                                        .classe(classeRepository.findById(5L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("5.5")
                                                        .descricao("Outros investimentos em bens materiais")
                                                        .classe(classeRepository.findById(5L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("6.1")
                                                        .descricao("Consultoria")
                                                        .classe(classeRepository.findById(6L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("6.2")
                                                        .descricao("Treinamentos")
                                                        .classe(classeRepository.findById(6L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("6.3")
                                                        .descricao("Outros investimentos desenv. empresarial")
                                                        .classe(classeRepository.findById(6L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("6.4")
                                                        .descricao("Outros investimentos")
                                                        .classe(classeRepository.findById(6L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("7.1")
                                                        .descricao("Entradas não operacionais")
                                                        .classe(classeRepository.findById(7L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("7.2")
                                                        .descricao("Saídas não operacionais")
                                                        .classe(classeRepository.findById(7L).get())
                                                        .build(),
                                        Subclasse.builder()
                                                        .codigo("10.99")
                                                        .descricao("Saldo Inicial")
                                                        .classe(classeRepository.findById(8L).get())
                                                        .build()));
                }

        }

        private void criarContas() {
                if (contaRepository.findAll().isEmpty()) {
                        List<Conta> contas = Arrays.asList(
                                        new Conta("1.1.1", "6131001", "Produto A", null, null, null, true, null),
                                        new Conta("1.1.2", "6131002", "Produto B", null, null, null, true, null),
                                        new Conta("1.1.3", "6131003", "Produto C", null, null, null, true, null),
                                        new Conta("1.2.1", "6211001", "Serviço A", null, null, null, true, null),
                                        new Conta("1.2.2", "6211002", "Serviço B", null, null, null, true, null),
                                        new Conta("1.2.3", "6211003", "Serviço C", null, null, null, true, null),
                                        new Conta("1.3.1", "", "Outras receitas de vendas", null, null, null, true,
                                                        null),
                                        new Conta("1.3.2", "66114", "Financeira", null, null, null, true, null),
                                        new Conta("1.3.3", "6641", "Investimento", null, null, null, true, null),

                                        new Conta("3.1.1", "7678", "Despesas Bancarias", null, null, null, true, null),
                                        new Conta("3.1.2", "752212", "Aluguel de máquinas TPA", null, null, null, true,
                                                        null),
                                        new Conta("3.1.3", "7678", "Outras despesas Financeiras", null, null, null,
                                                        true, null),
                                        new Conta("3.2.1", "75220", "Telefone", null, null, null, true, null),
                                        new Conta("3.2.2", "75220", "Internet", null, null, null, true, null),
                                        new Conta("3.2.3", "75212", "Energia elétrica", null, null, null, true, null),
                                        new Conta("3.2.4", "752211", "Renda", null, null, null, true, null),
                                        new Conta("3.2.5", "75211", "Água", null, null, null, true, null),
                                        new Conta("3.2.6", "75239", "Taxas", null, null, null, true, null),
                                        new Conta("3.2.7", "75223", "Transporte", null, null, null, true, null),
                                        new Conta("3.2.8", "75224", "Almoço / Supermercado / Refeições", null, null,
                                                        null, true, null),
                                        new Conta("3.2.9", "75230", "Contencios e Notariado", null, null, null, true,
                                                        null),
                                        new Conta("3.2.10", "752341", "Honorarios e Avenças", null, null, null, true,
                                                        null),
                                        new Conta("3.2.11", "75239001", "Mensalidade de softwares", null, null, null,
                                                        true, null),
                                        new Conta("3.2.12", "75227", "Segurança", null, null, null, true, null),
                                        new Conta("3.2.13", "???", "Outras despesas administrativas", null, null, null,
                                                        true, null),
                                        new Conta("3.3.1", "72211", "Salário de funcionários", null, null, null, true,
                                                        null),
                                        new Conta("3.3.2", "7271", "Formação", null, null, null, true, null),
                                        new Conta("3.3.3", "728219", "Seguro de saúde", null, null, null, true, null),
                                        new Conta("3.3.4", "728211", "Rescisão", null, null, null, true, null),
                                        new Conta("3.3.5", "72521", "INSS", null, null, null, true, null),
                                        new Conta("3.3.6", "72213", "13º e férias", null, null, null, true, null),
                                        new Conta("3.3.7", "728219", "Outras despesas com o pessoal", null, null, null,
                                                        true, null),
                                        new Conta("3.4.1", "75239001", "Manutenção máquinas e equipamentos", null, null,
                                                        null, true, null),
                                        new Conta("3.4.2", "75239001", "Serviços técnicos em geral", null, null, null,
                                                        true, null),
                                        new Conta("3.4.3", "75217", "Material de escritório", null, null, null, true,
                                                        null),
                                        new Conta("3.4.4", "75228", "Materiais de limpeza e manutenção", null, null,
                                                        null, true, null),
                                        new Conta("3.4.5", "752269", "Outras despesas com materiais", null, null, null,
                                                        true, null),
                                        new Conta("3.5.1", "752132", "Gasolina", null, null, null, true, null),
                                        new Conta("3.5.2", "752131", "Gasóleo", null, null, null, true, null),
                                        new Conta("3.5.3", "752264", "Manutenção de veículos", null, null, null, true,
                                                        null),
                                        new Conta("3.5.4", "75329", "Taxa de circulação", null, null, null, true, null),
                                        new Conta("3.5.5", "75223", "Estacionamento", null, null, null, true, null),
                                        new Conta("3.5.6", "752269", "Outras despesas com veículos", null, null, null,
                                                        true, null),
                                        new Conta("7.1.1", "3311101", "Emprestimo obtidos", null, null, null, true,
                                                        null),
                                        new Conta("7.1.2", "???", "Capitalização dos Sócios", null, null, null, true,
                                                        null),
                                        new Conta("7.1.3", "68031", "Venda de equipamentos usados", null, null, null,
                                                        true, null),
                                        new Conta("7.1.4", "6842", "Outras entradas não operacionais", null, null,
                                                        null, true, null),
                                        new Conta("7.2.1", "3311101", "Pagamento de empréstimos", null, null, null,
                                                        true, null),
                                        new Conta("7.2.2", "761111", "Juros bancários e por atraso", null, null, null,
                                                        true, null),
                                        new Conta("7.2.3", "???", "Pagamento de dívidas passadas", null, null, null,
                                                        true, null),
                                        new Conta("7.2.4", "35243", "Distribuição de lucros", null, null, null, true,
                                                        null),
                                        new Conta("7.2.5", "???", "Outras saídas não operacionais", null, null, null,
                                                        true, null)

                        );

                        criarContas(contas);
                }
        }

        private void criarSubcontas() {
                // List<Conta> subContas = Arrays.asList(
                // new Conta("7.2.5", "???", "Outras saídas não operacionais", null, null,
                // null));

                // criarSubcontas(subContas);
        }

        private void criarSubcontas(List<Conta> subContas) {
                for (Conta subConta : subContas) {
                        if (contaRepository.findByCodigo(subConta.getCodigo()).orElse(null) == null) {
                                String[] codigoParts = subConta.getCodigo().split("\\.");
                                if (codigoParts.length > 1) {
                                        String codigoPai = String.join(".",
                                                        Arrays.copyOfRange(codigoParts, 0, codigoParts.length - 1));
                                        Conta contaPai = contaRepository.findByCodigo(codigoPai).orElse(null);
                                        subConta.setContaPai(contaPai);
                                        subConta.setSubclasse(subConta.getContaPai().getSubclasse());
                                }
                                contaRepository.save(subConta);
                        }
                }
        }

        private void criarContas(List<Conta> contas) {
                for (Conta conta : contas) {
                        if (contaRepository.findByCodigo(conta.getCodigo()).orElse(null) == null) {
                                String[] codigoParts = conta.getCodigo().split("\\.");
                                if (codigoParts.length > 1) {
                                        String codigoSubclasse = codigoParts[0] + "." + codigoParts[1];
                                        Subclasse subclasse = subclasseRepository.findByCodigo(codigoSubclasse)
                                                        .orElse(null);
                                        conta.setSubclasse(subclasse);
                                        contaRepository.save(conta);
                                }
                        }
                }
        }

}
