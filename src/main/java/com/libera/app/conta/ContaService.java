package com.libera.app.conta;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.libera.app.exceptions.EntityNotFoundException;
import com.libera.app.subclasse.Subclasse;
import com.libera.app.subclasse.SubclasseRepository;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ContaService {

        private final ContaRepository contaRepository;
        private final SubclasseRepository subclasseRepository;

        public List<ContaResponse> buscarTodasContasPeloIdDaClasse(String classeId) {

                return contaRepository.findAllByClasseId(Base64Converter.base64ToNumber(classeId)).stream()
                                .map((item) -> ContaMapper.toContaResponse(item))
                                .toList();

        }

        @Transactional
        public void salvarConta(ContaRequest contaRequest, User user) {
                String novoCodigo = "";

                if (isConta(contaRequest.getCodigo())) {
                        // Lógica para salvar uma conta associada a outra conta (conta pai)
                        Conta contaPai = buscarContaPorCodigo(contaRequest.getCodigo());
                        novoCodigo = gerarCodigoSubconta(contaPai.getSubcontas().stream()
                                        .filter(conta -> conta.getCustomerCompany() == null
                                                        || (conta.getCustomerCompany() != null
                                                                        && conta.getCustomerCompany().getId().equals(
                                                                                        user.getCustomerCompany()
                                                                                                        .getId())))
                                        .sorted(Comparator.comparing(ContaService::convertToNumericList,
                                                        (list1, list2) -> {
                                                                for (int i = 0; i < Math.min(list1.size(),
                                                                                list2.size()); i++) {
                                                                        int comparison = list1.get(i)
                                                                                        .compareTo(list2.get(i));
                                                                        if (comparison != 0) {
                                                                                return comparison;
                                                                        }
                                                                }
                                                                return Integer.compare(list1.size(), list2.size());
                                                        }))
                                        .collect(Collectors.toList()), contaRequest.getCodigo());

                        Conta contaFilho = criarContaFilho(contaRequest, novoCodigo, user);
                        contaFilho.setSubclasse(contaPai.getSubclasse());
                        contaFilho.setContaPai(contaPai);

                        adicionarSubconta(contaPai, contaFilho);
                        contaRepository.save(contaPai);

                } else {
                        // Lógica para salvar uma conta associada a uma subclasse
                        Subclasse subclasse = buscarSubclassePorCodigo(contaRequest.getCodigo());
                        novoCodigo = gerarCodigoSubconta(subclasse.getContas().stream()
                                        .filter(conta -> conta.getCustomerCompany() == null
                                                        || (conta.getCustomerCompany() != null
                                                                        && conta.getCustomerCompany().getId().equals(
                                                                                        user.getCustomerCompany()
                                                                                                        .getId())))
                                        .sorted(Comparator.comparing(ContaService::convertToNumericList,
                                                        (list1, list2) -> {
                                                                for (int i = 0; i < Math.min(list1.size(),
                                                                                list2.size()); i++) {
                                                                        int comparison = list1.get(i)
                                                                                        .compareTo(list2.get(i));
                                                                        if (comparison != 0) {
                                                                                return comparison;
                                                                        }
                                                                }
                                                                return Integer.compare(list1.size(), list2.size());
                                                        }))
                                        .collect(Collectors.toList()), contaRequest.getCodigo());

                        Conta contaFilho = criarContaFilho(contaRequest, novoCodigo, user);
                        contaFilho.setSubclasse(subclasse);

                        adicionarContaNaSubclasse(subclasse, contaFilho);
                        subclasseRepository.save(subclasse);
                }
        }

        private static List<Integer> convertToNumericList(Conta conta) {
                return Arrays.stream(conta.getCodigo().trim().split("\\.")) // Divide pelo ponto "."
                                .map(Integer::parseInt) // Converte cada parte para número
                                .collect(Collectors.toList());
        }

        private Conta buscarContaPorCodigo(String codigo) {
                return contaRepository.findByCodigo(codigo.trim())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Nenhuma conta com o código " + codigo + " foi encontrada"));
        }

        private Subclasse buscarSubclassePorCodigo(String codigo) {
                return subclasseRepository.findSubclassePeloCodigo(codigo.trim())
                                .orElseThrow(() -> new EntityNotFoundException(
                                                "Nenhuma subclasse com o código " + codigo + " foi encontrada"));
        }

        private String gerarCodigoSubconta(List<Conta> subcontas, String codigoBase) {
                if (subcontas == null || subcontas.isEmpty()) {
                        return codigoBase + ".1";
                }

                String ultimoCodigo = subcontas.get(subcontas.size() - 1).getCodigo();
                // Escapa o ponto para fazer o split corretamente
                String[] codigoSplit = ultimoCodigo.split("\\.");

                // Verifica se a última parte do código é um número
                if (codigoSplit.length > 0) {
                        int ultimoNumero = Integer.parseInt(codigoSplit[codigoSplit.length - 1]);
                        return codigoBase + "." + (ultimoNumero + 1);
                } else {
                        // Caso contrário, retorna o código base com um ".0" por segurança
                        return codigoBase + ".1";
                }
        }

        private Conta criarContaFilho(ContaRequest contaRequest, String novoCodigo, User user) {
                contaRequest.setCodigo(novoCodigo);
                Conta conta = ContaMapper.toConta(contaRequest);
                conta.setCustomerCompany(user.getCustomerCompany());
                return conta;
        }

        private void adicionarSubconta(Conta contaPai, Conta contaFilho) {
                if (contaPai.getSubcontas() == null || contaPai.getSubcontas().isEmpty()) {
                        contaPai.setSubcontas(new ArrayList<>(Arrays.asList(contaFilho)));
                } else {
                        contaPai.getSubcontas().add(contaFilho);
                }
        }

        private void adicionarContaNaSubclasse(Subclasse subclasse, Conta contaFilho) {
                if (subclasse.getContas() == null || subclasse.getContas().isEmpty()) {
                        subclasse.setContas(new ArrayList<>(Arrays.asList(contaFilho)));
                } else {
                        subclasse.getContas().add(contaFilho);
                }
        }

        private boolean isConta(String codigo) {
                return codigo.length() >= 5;
        }

}
