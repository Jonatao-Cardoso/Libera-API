package com.libera.app.documents.category;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentCategoryRepository extends JpaRepository<DocumentCategory, Long> {
    Optional<DocumentCategory> findByName(String name);
    List<DocumentCategory> findAllByOrderByNameAsc();
    List<DocumentCategory> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
}
