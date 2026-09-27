package com.shopnest.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime placedAt;
    private String shippingAddress; // flattened "line1, city - pincode" for display
    private List<OrderItemResponse> items;
}
