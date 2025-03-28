package com.libera.app.document.type;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTypeRepository extends JpaRepository<DocumentType, Long> {
    List<DocumentType> findAllByOrderByNameAsc();
    List<DocumentType> findByDocumentCategoryIdOrderByNameAsc(Long documentCategoryId);
    List<DocumentType> findByNameContainingIgnoreCaseOrderByNameAsc(String name);
    List<DocumentType> findByNameContainingIgnoreCaseAndDocumentCategoryIdOrderByNameAsc(String name, Long documentCategoryId);
    List<DocumentType> findAllByCustomerCompaniesId(Long customerCompanyId);
}
