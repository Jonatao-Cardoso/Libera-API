package com.libera.app.service.requests;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

        List<ServiceRequest> findByStatusOrderByDataCriacaoDesc(ServiceRequestStatus status);

        @Query("""
                        SELECT sr FROM ServiceRequest sr
                        WHERE DATE(sr.dataCriacao) BETWEEN :start AND :end ORDER BY sr.dataCriacao DESC
                        """)
        List<ServiceRequest> findAllByDateInterval(@Param("start") LocalDate start, @Param("end") LocalDate end);

        @Query("""
                        SELECT sr FROM ServiceRequest sr
                        WHERE sr.status = :status AND DATE(sr.dataCriacao) BETWEEN :start AND :end ORDER BY sr.dataCriacao DESC
                        """)
        List<ServiceRequest> findAllByStatusAndDateInterval(@Param("status") ServiceRequestStatus status,
                        @Param("start") LocalDate start, @Param("end") LocalDate end);

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'COMPLETED'
                        """)
        long countTotalCompleted();

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'CANCELLED'
                        """)
        long countTotalCancelled();

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'IN_PROGRESS'
                        """)
        long countTotalInProgress();

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'OVERDUE'
                        """)
        long countTotalOverdue();

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'COMPLETED' AND sr.customerCompany.id = :companyId
                        """)
        long countTotalCompletedByCompany(@Param("companyId") Long companyId);

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'CANCELLED' AND sr.customerCompany.id = :companyId
                        """)
        long countTotalCancelledByCompany(@Param("companyId") Long companyId);

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'IN_PROGRESS' AND sr.customerCompany.id = :companyId
                        """)
        long countTotalInProgressByCompany(@Param("companyId") Long companyId);

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.status = 'OVERDUE' AND sr.customerCompany.id = :companyId
                        """)
        long countTotalOverdueByCompany(@Param("companyId") Long companyId);

        @Query("""
                        SELECT COUNT(sr) FROM ServiceRequest sr
                        WHERE sr.customerCompany.id = :companyId
                        """)
        long countTotalByCompany(@Param("companyId") Long companyId);

        List<ServiceRequest> findAllByCustomerCompanyIdOrderByDataCriacaoDesc(Long id);

        List<ServiceRequest> findAllByCustomerCompanyIdAndStatusOrderByDataCriacaoDesc(Long id,
                        ServiceRequestStatus status);

        @Query("""
                        SELECT sr FROM ServiceRequest sr
                        WHERE sr.customerCompany.id = :companyId AND DATE(sr.dataCriacao) BETWEEN :start AND :end ORDER BY sr.dataCriacao DESC
                        """)
        List<ServiceRequest> findAllByCustomerCompanyAndDateInterval(@Param("companyId") Long companyId,
                        @Param("start") LocalDate start, @Param("end") LocalDate end);

        @Query("""
                        SELECT sr FROM ServiceRequest sr
                        WHERE sr.customerCompany.id = :companyId AND sr.status = :status AND DATE(sr.dataCriacao) BETWEEN :start AND :end ORDER BY sr.dataCriacao DESC
                        """)
        List<ServiceRequest> findAllByCustomerCompanyAndStatusAndDateInterval(@Param("companyId") Long companyId,
                        @Param("start") LocalDate start, @Param("end") LocalDate end,
                        @Param("status") ServiceRequestStatus status);

}
