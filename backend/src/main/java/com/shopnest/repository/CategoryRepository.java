package com.shopnest.repository;

import com.shopnest.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Spring Data JPA implements this automatically from the method name -
    // no SQL or implementation needed. Used to enforce "category name must be unique".
    boolean existsByNameIgnoreCase(String name);

    Optional<Category> findByNameIgnoreCase(String name);
}
