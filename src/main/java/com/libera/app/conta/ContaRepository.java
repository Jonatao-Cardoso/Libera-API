package com.libera.app.conta;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContaRepository extends JpaRepository<Conta, Long> {

        // Busca uma conta pelo seu código
        Optional<Conta> findByCodigo(String codigo);

        // Busca todas as contas permanentes ou pelo ano de exercicio com base na classe
        // pertencente
        @Query("""
                        SELECT c FROM Conta c
                        WHERE c.subclasse.classe.id = :classeId
                        ORDER BY c.codigo ASC
                                                """)
        List<Conta> findTodasContasByClassePertencente(@Param("classeId") Long classeId);

        // Buscando contas pelo código ou nome com base na classe pertencente
        @Query("""
                        SELECT c FROM Conta c
                        WHERE c.subclasse.classe.id = :classeId
                        AND (c.nome LIKE :buscarPeloNomeOuCodigo OR c.codigo LIKE :buscarPeloNomeOuCodigo) ORDER BY c.codigo ASC
                                """)
        List<Conta> findContasByNomeOrCodigoByClassePertencente(
                        @Param("buscarPeloNomeOuCodigo") String buscarPeloNomeOuCodigo,
                        @Param("classeId") Long classeId);

        // Buscando contas pelo código ou nome
        @Query("""
                        SELECT c FROM Conta c WHERE c.nome LIKE :buscarPeloNomeOuCodigo OR c.codigo LIKE :buscarPeloNomeOuCodigo ORDER BY c.codigo ASC
                        """)
        List<Conta> findContasByNomeOrCodigo(@Param("buscarPeloNomeOuCodigo") String buscarPeloNomeOuCodigo);

        @Query("""
                        SELECT c FROM Conta c WHERE c.subclasse.classe.id = :classeId
                        """)
        List<Conta> findAllByClasseId(@Param("classeId") Long classeId);

}
