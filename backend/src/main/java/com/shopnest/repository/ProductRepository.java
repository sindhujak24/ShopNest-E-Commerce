package com.shopnest.repository;

import com.shopnest.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Custom JPQL: one query handles "search by keyword", "filter by category",
    // both, or neither (browse-all) - the :param IS NULL OR ... trick makes each
    // filter optional. Simpler than building a Specification for this project's size.
    @Query("""
            SELECT p FROM Product p
            WHERE p.active = true
            AND (:categoryId IS NULL OR p.category.id = :categoryId)
            AND (:keyword IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Product> search(@Param("keyword") String keyword,
                          @Param("categoryId") Long categoryId,
                          Pageable pageable);
}
