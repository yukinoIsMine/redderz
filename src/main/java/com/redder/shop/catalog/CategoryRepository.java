package com.redder.shop.catalog;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** For the category dropdowns, in A–Z order. */
    List<Category> findAllByOrderByNameAsc();
    
    boolean existsByName(String name);

    boolean existsBySlug(String slug);
}