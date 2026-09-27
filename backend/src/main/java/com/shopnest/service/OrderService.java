package com.shopnest.service;

import com.shopnest.dto.CheckoutRequest;
import com.shopnest.dto.OrderResponse;

import java.util.List;

public interface OrderService {
    OrderResponse checkout(String userEmail, CheckoutRequest request);
    List<OrderResponse> getMyOrders(String userEmail);
    OrderResponse getMyOrderById(String userEmail, Long orderId);

    // Admin
    List<OrderResponse> getAllOrders();
    OrderResponse updateOrderStatus(Long orderId, String newStatus);
}
