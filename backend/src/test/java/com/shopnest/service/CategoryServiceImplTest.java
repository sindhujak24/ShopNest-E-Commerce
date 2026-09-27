package com.shopnest.service;

import com.shopnest.dto.CategoryRequest;
import com.shopnest.dto.CategoryResponse;
import com.shopnest.entity.Category;
import com.shopnest.exception.DuplicateResourceException;
import com.shopnest.exception.ResourceNotFoundException;
import com.shopnest.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

// This is a pure unit test: the real database is never touched.
// CategoryRepository is mocked, so we're only testing CategoryServiceImpl's
// own logic (duplicate check, not-found handling, mapping) in isolation.
// Contrast with an integration test, which would spin up real Spring context
// + a real (or in-memory) database - those come later for the full workflows.
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void createCategory_savesAndReturnsCategory_whenNameIsUnique() {
        CategoryRequest request = new CategoryRequest();
        request.setName("Electronics");
        request.setDescription("Gadgets and devices");

        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(false);
        when(categoryRepository.save(org.mockito.ArgumentMatchers.any(Category.class)))
                .thenAnswer(invocation -> {
                    Category c = invocation.getArgument(0);
                    c.setId(1L);
                    return c;
                });

        CategoryResponse response = categoryService.createCategory(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Electronics");
    }

    @Test
    void createCategory_throwsDuplicateResourceException_whenNameAlreadyExists() {
        CategoryRequest request = new CategoryRequest();
        request.setName("Electronics");

        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void getCategoryById_throwsResourceNotFoundException_whenIdDoesNotExist() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
