package com.libera.app.category;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByRef(String ref);

    List<Category> findAllByCustomerCompanyId(Long id);
}
