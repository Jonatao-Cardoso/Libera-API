package com.libera.app.document;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.libera.app.customer.company.CustomerCompany;

public interface DocumentRepository extends JpaRepository<Document, Long> {
        boolean existsByName(String name);

        @Query("""
                        SELECT DISTINCT d.documentYear FROM Document d
                                """)
        List<Integer> findAllDistinctYears();

        @Query("SELECT d FROM Document d " +
                        "JOIN d.createdBy u " +
                        "JOIN u.roles r " +
                        "WHERE d.customerCompany.id = :customerCompanyId " +
                        "AND r.name = 'ROOT' " +
                        "ORDER BY d.dataCriacao DESC")
        List<Document> findByCustomerCompanyAndRootUser(@Param("customerCompanyId") Long customerCompanyId);

        @Query("SELECT d FROM Document d " +
                        "JOIN d.createdBy u " +
                        "JOIN u.roles r " +
                        "WHERE d.customerCompany.id = :customerCompanyId " +
                        "AND (r.name = 'ADMIN' OR r.name = 'USER') " +
                        "ORDER BY d.dataCriacao DESC")
        List<Document> findByCustomerCompanyAndUser(@Param("customerCompanyId") Long customerCompanyId);

        @Query("""
                        SELECT d FROM Document d
                        JOIN d.createdBy u
                        JOIN u.roles r
                        WHERE d.customerCompany.id = :customerCompanyId
                        AND r.name = 'ROOT' AND d.name LIKE :name
                        ORDER BY d.dataCriacao DESC
                                                """)
        List<Document> findByCustomerCompanyAndRootUserAndName(@Param("customerCompanyId") Long customerCompanyId,
                        @Param("name") String name);

        @Query("""
                        SELECT d FROM Document d
                        JOIN d.createdBy u
                        JOIN u.roles r
                        WHERE d.customerCompany.id = :customerCompanyId
                        AND r.name = 'ROOT' AND d.documentType.id = :documentTypeId
                        ORDER BY d.dataCriacao DESC
                                                """)
        List<Document> findByCustomerCompanyAndRootUserAndDocumentTypeId(
                        @Param("customerCompanyId") Long customerCompanyId,
                        @Param("documentTypeId") Long documentTypeId);

        @Query("""
                        SELECT d FROM Document d
                        JOIN d.createdBy u
                        JOIN u.roles r
                        WHERE d.customerCompany.id = :customerCompanyId
                        AND r.name = 'ROOT' AND d.documentType.documentCategory.id = :documentCategoryId
                        ORDER BY d.dataCriacao DESC
                                                """)
        List<Document> findByCustomerCompanyAndRootUserAndDocumentCategoryId(
                        @Param("customerCompanyId") Long customerCompanyId,
                        @Param("documentCategoryId") Long documentCategoryId);

        @Query("""
                        SELECT d FROM Document d
                        JOIN d.createdBy u
                        JOIN u.roles r
                        WHERE d.customerCompany.id = :customerCompanyId
                        AND (r.name = 'ADMIN' OR r.name = 'USER') AND d.name LIKE :name
                        ORDER BY d.dataCriacao DESC
                                                """)
        Optional<Document> findByCustomerCompanyAndUserAndName(
                        @Param("customerCompanyId") Long customerCompanyId,
                        @Param("name") String name);

        @Query("""
                        SELECT d FROM Document d
                        JOIN d.createdBy u
                        JOIN u.roles r
                        WHERE d.customerCompany.id = :customerCompanyId
                        AND (r.name = 'ADMIN' OR r.name = 'USER') AND d.documentType.id = :documentTypeId
                        ORDER BY d.dataCriacao DESC
                                                """)
        Optional<Document> findByCustomerCompanyAndUserAndDocumentTypeId(
                        @Param("customerCompanyId") Long customerCompanyId,
                        @Param("documentTypeId") Long documentTypeId);

        @Query("""
                        SELECT d FROM Document d
                        JOIN d.createdBy u
                        JOIN u.roles r
                        WHERE d.customerCompany.id = :customerCompanyId
                        AND (r.name = 'ADMIN' OR r.name = 'USER') AND d.documentType.documentCategory.id = :documentCategoryId
                        ORDER BY d.dataCriacao DESC
                                                """)
        Optional<Document> findByCustomerCompanyAndUserAndDocumentCategoryId(
                        @Param("customerCompanyId") Long customerCompanyId,
                        @Param("documentCategoryId") Long documentCategoryId);

}
