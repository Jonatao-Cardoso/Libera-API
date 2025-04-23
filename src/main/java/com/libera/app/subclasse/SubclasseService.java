package com.libera.app.subclasse;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.libera.app.conta.Conta;
import com.libera.app.conta.ContaRepository;
import com.libera.app.user.User;
import com.libera.app.utils.Base64Converter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SubclasseService {

        private final SubclasseRepository repository;
        private final ContaRepository contaRepository;

        public List<SubclasseResponse> buscarTodasSubclasses(User user) {
                List<Subclasse> listResponse = repository.buscarTodasSubclasses(user.getCustomerCompany().getId())
                                .stream().sorted(Comparator.comparing(SubclasseService::convertToNumericList,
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
                                .collect(Collectors.toList());

                // Extrair os IDs das subclasses retornadas na página
                List<Long> subclasseIds = listResponse
                                .stream()
                                .map(Subclasse::getId)
                                .collect(Collectors.toList());

                // Carregar as contas com os mesmos filtros aplicados
                List<Conta> contas = contaRepository.findFilteredContasBySubclasseIds(subclasseIds,
                                user.getCustomerCompany().getId());

                // Mapear as contas para as respectivas subclasses
                Map<Long, List<Conta>> contasMap = contas.stream()
                                .sorted(Comparator.comparing(SubclasseService::convertToNumericList,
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
                                .collect(Collectors.groupingBy(c -> c.getSubclasse().getId()));

                // Atribuir as contas às subclasses
                listResponse.forEach(
                                s -> s.setContas(contasMap.getOrDefault(s.getId(), Collections.emptyList())));

                return listResponse.stream()
                                .map(SubclasseMapper::toSubclasseResponse)
                                .toList();
        }

        private static List<Integer> convertToNumericList(Conta conta) {
                return Arrays.stream(conta.getCodigo().trim().split("\\.")) // Divide pelo ponto "."
                                .map(Integer::parseInt) // Converte cada parte para número
                                .collect(Collectors.toList());
        }

        private static List<Integer> convertToNumericList(Subclasse conta) {
                return Arrays.stream(conta.getCodigo().trim().split("\\.")) // Divide pelo ponto "."
                                .map(Integer::parseInt) // Converte cada parte para número
                                .collect(Collectors.toList());
        }

        public List<SubclasseResponse> buscarTodasSubclassesMaisNomeECodigoDeConta(String busca,
                        User user) {
                List<Subclasse> listResponse = repository.buscarTodasSubclassesMaisNomeECodigoDeConta("%" + busca + "%",
                                user.getCustomerCompany().getId()).stream()
                                .sorted(Comparator.comparing(SubclasseService::convertToNumericList,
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
                                .collect(Collectors.toList());

                // Extrair os IDs das subclasses retornadas na página
                List<Long> subclasseIds = listResponse.stream()
                                .map(Subclasse::getId)
                                .collect(Collectors.toList());

                // Carregar as contas com os mesmos filtros aplicados
                List<Conta> contas = contaRepository.findFilteredContasBySubclasseIdsAndBusca(subclasseIds,
                                user.getCustomerCompany().getId(),
                                "%" + busca + "%");

                // Mapear as contas para as respectivas subclasses
                Map<Long, List<Conta>> contasMap = contas.stream()
                                .sorted(Comparator.comparing(SubclasseService::convertToNumericList,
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
                                .collect(Collectors.groupingBy(c -> c.getSubclasse().getId()));

                // Atribuir as contas às subclasses
                listResponse.forEach(
                                s -> s.setContas(contasMap.getOrDefault(s.getId(), Collections.emptyList())));

                return listResponse.stream()
                                .map(SubclasseMapper::toSubclasseResponse)
                                .toList();
        }

        public List<SubclasseResponse> buscarTodasSubclassesPelaClasseId(String classeId, User user) {
                return repository
                                .buscarTodasSubclassesPelaClasseId(Base64Converter.base64ToNumber(classeId),
                                                user.getCustomerCompany().getId())
                                .stream()
                                .map(SubclasseMapper::toSubclasseResponse).toList();
        }

        public List<SubclasseResponse> buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(String classeId,
                        String busca, User user) {
                return repository
                                .buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(
                                                Base64Converter.base64ToNumber(classeId),
                                                "%" + busca + "%",
                                                user.getCustomerCompany().getId())
                                .stream().map(SubclasseMapper::toSubclasseResponse).toList();
        }

        public SubclasseResponse buscarSubclasse(String subclasseId, User user) {
                Subclasse response = repository.buscarSubclasse(Base64Converter.base64ToNumber(subclasseId), user.getCustomerCompany().getId());

                // Carregar as contas com os mesmos filtros aplicados
                List<Conta> contas = contaRepository.findFilteredContasBySubclasseId(response.getId(),
                                user.getCustomerCompany().getId());

                // Mapear as contas para as respectivas subclasses
                Map<Long, List<Conta>> contasMap = contas.stream()
                                .sorted(Comparator.comparing(SubclasseService::convertToNumericList,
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
                                .collect(Collectors.groupingBy(c -> c.getSubclasse().getId()));

                response.setContas(contasMap.getOrDefault(response.getId(), Collections.emptyList()));

                return SubclasseMapper.toSubclasseResponse(response);
        }

}
