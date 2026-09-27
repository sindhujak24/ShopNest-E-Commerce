package com.shopnest.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OrderStatusUpdateRequest {
    @NotBlank(message = "Status is required")
    private String status; // validated against the OrderStatus enum in the service layer
}
