package com.libera.app.subclasse;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubclasseRepository extends JpaRepository<Subclasse, Long> {
        Optional<Subclasse> findByCodigo(String codigo);

        @Query("""
                        SELECT DISTINCT s FROM Subclasse s
                        LEFT JOIN FETCH s.contas c
                        WHERE s.codigo = :codigo AND LENGTH(c.codigo) = :comprimentoCodigoAlvo
                        ORDER BY c.codigo ASC
                        """)
        Optional<Subclasse> findSubclassePeloCodigo(@Param("codigo") String codigo,
                        @Param("comprimentoCodigoAlvo") Integer comprimentoCodigoAlvo);

        @Query("""
                        SELECT DISTINCT s FROM Subclasse s
                        LEFT JOIN FETCH s.contas c
                        WHERE s.classe.id = :classeId
                        ORDER BY s.codigo ASC, c.codigo ASC
                        """)
        List<Subclasse> buscarTodasSubclassesPelaClasseId(@Param("classeId") Long classeId);

        @Query("""
                        SELECT DISTINCT s FROM Subclasse s
                                LEFT JOIN FETCH s.contas c
                                WHERE s.classe.id = :classeId
                                AND (
                                    (:busca IS NULL OR s.codigo LIKE :busca)
                                    OR (:busca IS NULL OR s.descricao LIKE :busca)
                                    OR (c IS NOT NULL AND (
                                        (:busca IS NULL OR c.codigo LIKE :busca)
                                        OR (:busca IS NULL OR c.nome LIKE :busca)
                                    ))
                                )
                                ORDER BY s.codigo ASC, c.codigo ASC
                                                """)
        List<Subclasse> buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(@Param("classeId") Long classeId,
                        @Param("busca") String busca);

        @Query("""
                                SELECT s FROM Subclasse s
                                WHERE s.id IN (
                                SELECT DISTINCT s.id FROM Subclasse s
                                JOIN s.contas c
                                )
                                ORDER BY s.codigo ASC
                        """)
        List<Subclasse> buscarTodasSubclasses();

        @Query("""
                        SELECT s FROM Subclasse s
                        WHERE
                        (
                                (:busca IS NULL OR s.codigo LIKE :busca) OR (:busca IS NULL OR s.descricao LIKE :busca)
                                OR EXISTS
                                (SELECT c FROM s.contas c WHERE ((:busca IS NULL OR c.codigo LIKE :busca) OR (:busca IS NULL OR c.nome LIKE :busca)))
                        )
                        ORDER BY s.codigo ASC
                        """)
        List<Subclasse> buscarTodasSubclassesMaisNomeECodigoDeConta(
                        @Param("busca") String busca);

}
