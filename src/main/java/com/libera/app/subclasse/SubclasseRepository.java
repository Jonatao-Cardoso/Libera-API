package com.libera.app.subclasse;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubclasseRepository extends JpaRepository<Subclasse, Long> {
        Optional<Subclasse> findByCodigo(String codigo);

        @Query("""
                        SELECT DISTINCT s FROM Subclasse s
                        LEFT JOIN FETCH s.contas c
                        WHERE s.codigo = :codigo
                        ORDER BY c.codigo ASC
                        """)
        Optional<Subclasse> findSubclassePeloCodigo(@Param("codigo") String codigo);

        @Query("""
                            SELECT DISTINCT s FROM Subclasse s
                            LEFT JOIN s.contas c
                            WHERE (c IS NULL OR c.customerCompany IS NULL OR c.customerCompany.id = :companyId)
                            ORDER BY s.codigo ASC
                        """)

        List<Subclasse> buscarTodasSubclasses(
                        @Param("companyId") Long companyId);

        @Query("""
                        SELECT s FROM Subclasse s
                        WHERE
                        (
                                (s.codigo LIKE :busca OR s.descricao LIKE :busca)
                                OR EXISTS (
                                SELECT c FROM s.contas c
                                WHERE (
                                        (c.codigo LIKE :busca OR c.nome LIKE :busca)
                                        AND (c.customerCompany IS NULL OR c.customerCompany.id = :companyId)
                                ))
                        )
                        ORDER BY s.codigo ASC
                        """)
        List<Subclasse> buscarTodasSubclassesMaisNomeECodigoDeConta(@Param("busca") String busca,
                        @Param("companyId") Long companyId);

        @Query("""
                        SELECT DISTINCT s FROM Subclasse s
                        LEFT JOIN FETCH s.contas c
                        WHERE s.classe.id = :classeId
                        AND (c.customerCompany IS NULL OR c.customerCompany.id = :companyId)
                        ORDER BY s.codigo ASC, c.codigo ASC
                        """)
        List<Subclasse> buscarTodasSubclassesPelaClasseId(@Param("classeId") Long classeId,
                        @Param("companyId") Long companyId);

        @Query("""
                        SELECT DISTINCT s FROM Subclasse s
                                LEFT JOIN FETCH s.contas c
                                WHERE s.classe.id = :classeId
                                AND ((s.codigo LIKE :busca OR s.descricao LIKE :busca) OR (c.codigo LIKE :busca OR c.nome LIKE :busca))
                                AND (c.customerCompany IS NULL OR c.customerCompany.id = :companyId)
                                ORDER BY s.codigo ASC, c.codigo ASC
                                                """)
        List<Subclasse> buscarTodasSubclassesPelaClasseIdMaisNomeECodigoDeConta(@Param("classeId") Long classeId,
                        @Param("busca") String busca, @Param("companyId") Long companyId);

        @Query("""
                            SELECT DISTINCT s FROM Subclasse s
                            LEFT JOIN s.contas c
                            WHERE s.id = :subclasseId AND (c IS NULL OR c.customerCompany IS NULL OR c.customerCompany.id = :companyId)
                            ORDER BY s.codigo ASC
                        """)
        Subclasse buscarSubclasse(@Param("subclasseId") Long subclasseId, @Param("companyId") Long companyId);

}
