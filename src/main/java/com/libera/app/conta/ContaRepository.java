package com.libera.app.conta;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContaRepository extends JpaRepository<Conta, Long> {

        // Busca uma conta pelo seu código
        Optional<Conta> findByCodigo(String codigo);

        @Query("""
                        SELECT c FROM Conta c
                        WHERE c.subclasse.classe.id = :classeId
                        """)
        List<Conta> findAllByClasseId(@Param("classeId") Long classeId);

        @Query("""
                        SELECT c FROM Conta c
                        WHERE c.subclasse.id IN :subclasseIds
                        AND (c.customerCompany IS NULL OR c.customerCompany.id = :companyId) ORDER BY c.codigo ASC
                        """)
        List<Conta> findFilteredContasBySubclasseIds(@Param("subclasseIds") List<Long> subclasseIds,
                        @Param("companyId") Long companyId);

        @Query("""
                        SELECT c FROM Conta c
                        WHERE c.subclasse.id = :subclasseId
                        AND (c.customerCompany IS NULL OR c.customerCompany.id = :companyId) ORDER BY c.codigo ASC
                        """)
        List<Conta> findFilteredContasBySubclasseId(@Param("subclasseId") Long subclasseId,
                        @Param("companyId") Long companyId);

        @Query("""
                        SELECT c FROM Conta c
                        WHERE c.subclasse.id IN :subclasseIds
                        AND (c.customerCompany IS NULL OR c.customerCompany.id = :companyId)
                        AND (c.codigo LIKE :busca OR c.nome LIKE :busca ) ORDER BY c.codigo ASC
                        """)
        List<Conta> findFilteredContasBySubclasseIdsAndBusca(@Param("subclasseIds") List<Long> subclasseIds,
                        @Param("companyId") Long companyId,
                        @Param("busca") String busca);

}
