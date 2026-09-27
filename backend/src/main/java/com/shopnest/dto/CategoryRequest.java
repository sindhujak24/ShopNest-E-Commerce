package com.shopnest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// What the client sends when creating/updating a category.
// Kept separate from the Category entity so the API contract doesn't
// change every time the entity changes internally (e.g. adding audit fields).
@Data
public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name must be under 100 characters")
    private String name;

    @Size(max = 500, message = "Description must be under 500 characters")
    private String description;
}
