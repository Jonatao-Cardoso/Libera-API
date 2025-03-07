package com.libera.app.notification.admin;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libera.app.notification.NotificationTarget;

public interface NotificationAdminRepository extends JpaRepository<NotificationAdmin, Long> {
        List<NotificationAdmin> findAllByTarget(NotificationTarget target);

        @Query("""
                        SELECT n FROM NotificationAdmin n
                        WHERE DATE(n.dataCriacao) BETWEEN :start AND :end
                        """)
        List<NotificationAdmin> findAllByDateInterval(@Param("start") LocalDate start, @Param("end") LocalDate end);

        @Query("""
                        SELECT n FROM NotificationAdmin n
                        WHERE DATE(n.dataCriacao) BETWEEN :start AND :end AND n.target = :target
                        """)
        List<NotificationAdmin> findAllByTargetAndDateInterval(@Param("start") LocalDate start,
                        @Param("end") LocalDate end, @Param("target") NotificationTarget target);
}
