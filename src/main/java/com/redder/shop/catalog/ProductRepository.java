package com.redder.shop.catalog;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Shop page: active products only, filtered by name and (optionally) category. */
    @EntityGraph(attributePaths = "category")
    @Query("""
        select p from Product p
        where p.active = true
          and lower(p.name) like lower(concat('%', :q, '%'))
          and (:categoryId is null or p.category.id = :categoryId)
        """)
    Page<Product> search(@Param("q") String q,
                         @Param("categoryId") Long categoryId,
                         Pageable pageable);

    /** Detail page: one product, only if it is not hidden. */
    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndActiveTrue(Long id);

    /** Admin list: every product, hidden ones included. */
    @EntityGraph(attributePaths = "category")
    @Query("select p from Product p")
    Page<Product> findAllWithCategory(Pageable pageable);
}