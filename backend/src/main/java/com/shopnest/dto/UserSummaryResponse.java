package com.shopnest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

// Used by the admin "view users" screen. Deliberately excludes the password
// hash - this is exactly the kind of leak DTOs exist to prevent.
@Data
@AllArgsConstructor
public class UserSummaryResponse {
    private Long id;
    private String fullName;
    private String email;
    private List<String> roles;
    private LocalDateTime createdAt;
}
