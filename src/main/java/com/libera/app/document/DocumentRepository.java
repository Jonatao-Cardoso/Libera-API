package com.libera.app.document;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository  extends JpaRepository<Document, Long> {
    boolean existsByName(String name);
    List<Document> findAllByOrderByNameAsc();
    List<Document> findByDocumentTypeIdOrderByNameAsc(Long documentTypeId);
    List<Document> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
    List<Document> findByNameContainingIgnoreCaseAndDocumentTypeIdOrderByNameAsc(String name, Long documentTypeId);
}
