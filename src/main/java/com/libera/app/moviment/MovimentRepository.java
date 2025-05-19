package com.libera.app.moviment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovimentRepository extends JpaRepository<Moviment, Long> {

    @Query("""
                SELECT SUM(m.saida) FROM Moviment m WHERE m.nature = 'OUT'
                AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsOut(@Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.entrada) FROM Moviment m WHERE m.nature = 'IN'
                AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsIn(@Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.saida) FROM Moviment m WHERE m.nature = 'OUT'
                AND m.bank.id = :bankId
                AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsOutByBank(@Param("bankId") Long bankId, @Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.entrada) FROM Moviment m WHERE m.nature = 'IN'
                AND m.bank.id = :bankId
                AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsInByBank(@Param("bankId") Long bankId, @Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.saida) FROM Moviment m WHERE m.nature = 'OUT'
                AND DATE(m.movimentDate) BETWEEN :start AND :end AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsOutDateInterval(@Param("start") LocalDate start, @Param("end") LocalDate end,
            @Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.entrada) FROM Moviment m WHERE m.nature = 'IN'
                AND DATE(m.movimentDate) BETWEEN :start AND :end
                AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsInDateInterval(@Param("start") LocalDate start, @Param("end") LocalDate end,
            @Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.saida) FROM Moviment m WHERE m.nature = 'OUT'
                AND DATE(m.movimentDate) BETWEEN :start AND :end
                AND m.bank.id = :bankId AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsOutDateIntervalAndBank(@Param("bankId") Long bankId, @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("companyId") Long companyId);

    @Query("""
                SELECT SUM(m.entrada) FROM Moviment m WHERE m.nature = 'IN'
                AND DATE(m.movimentDate) BETWEEN :start AND :end
                AND m.bank.id = :bankId
                AND m.customerCompany.id = :companyId
            """)
    BigDecimal findAllMovimentsInDateIntervalAndBank(@Param("bankId") Long bankId, @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("companyId") Long companyId);

    List<Moviment> findAllByCustomerCompanyId(Long companyId);

    @Query("""
            SELECT m FROM Moviment m
            WHERE DATE(m.movimentDate) BETWEEN :start AND :end AND m.customerCompany.id = :companyId
            """)
    List<Moviment> allMovimentsByCompanyAndDateInterval(@Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("companyId") Long companyId);

    @Query("""
            SELECT m FROM Moviment m
            WHERE DATE(m.movimentDate) BETWEEN :start AND :end AND m.bank.id = :bankId
            AND m.customerCompany.id = :companyId
            """)
    List<Moviment> allMovimentsByCompanyAndDateIntervalAndBank(@Param("bankId") Long bankId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end,
            @Param("companyId") Long companyId);

    @Query("""
            SELECT m FROM Moviment m
            WHERE m.bank.id = :bankId AND m.customerCompany.id = :companyId
            """)
    List<Moviment> allMovimentsByCompanyAndBank(@Param("bankId") Long bankId,
            @Param("companyId") Long companyId);

    @Query("""
                SELECT new com.libera.app.moviment.MonthlyMovimentSummary(
                    MONTH(m.movimentDate) AS month,
                    COALESCE(SUM(m.entrada), 0) AS totalIn,
                    COALESCE(SUM(m.saida), 0) AS totalOut
                )
                FROM Moviment m
                WHERE m.customerCompany.id = :companyId
                AND YEAR(m.movimentDate) = YEAR(CURRENT_DATE)
                GROUP BY MONTH(m.movimentDate)
                ORDER BY MONTH(m.movimentDate)
            """)
    List<MonthlyMovimentSummary> findMonthlyTotalsByCompany(@Param("companyId") Long companyId);

}
