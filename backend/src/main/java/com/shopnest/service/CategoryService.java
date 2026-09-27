package com.shopnest.service;

import com.shopnest.dto.CategoryRequest;
import com.shopnest.dto.CategoryResponse;

import java.util.List;

// The interface is what the controller depends on, not the concrete class.
// Why bother for a project this size? Two honest reasons:
// 1. It's the standard Spring convention you'll see in every real codebase -
//    interviewers expect you to recognize and explain the pattern.
// 2. It makes unit testing the controller easy: you can mock this interface
//    without touching the real database logic.
public interface CategoryService {
    CategoryResponse createCategory(CategoryRequest request);
    CategoryResponse getCategoryById(Long id);
    List<CategoryResponse> getAllCategories();
    CategoryResponse updateCategory(Long id, CategoryRequest request);
    void deleteCategory(Long id);
}
