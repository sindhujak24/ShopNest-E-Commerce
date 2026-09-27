package com.shopnest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// What the API returns. For Category this looks almost identical to the
// entity - the real payoff of DTOs shows up later with User (password stays
// out of the response) and Product (nested Category summary instead of the
// full JPA entity, avoiding lazy-loading issues in JSON serialization).
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    private Long id;
    private String name;
    private String description;
}
