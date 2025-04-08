package com.libera.app.article;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findAllByCustomerCompanyId(Long id);

    @Query("SELECT a FROM Article a WHERE a.customerCompany.id = :companyId AND a.name LIKE :search OR a.barcode LIKE :search")
    List<Article> findAllByCustomerCompanyIdAndName(@Param("companyId") Long companyId, @Param("search") String search);

    @Query("SELECT a FROM Article a WHERE a.customerCompany.id = :companyId AND a.category.id = :categoryId")
    List<Article> findAllByCustomerCompanyIdAndCategoryId(@Param("companyId") Long companyId,
            @Param("categoryId") Long categoryId);

}
